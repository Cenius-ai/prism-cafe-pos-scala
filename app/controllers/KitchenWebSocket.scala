package controllers

import javax.inject.{Inject, Singleton}
import akka.actor.{Actor, ActorRef, ActorSystem, PoisonPill, Props}
import akka.stream.Materializer
import play.api.libs.json.JsValue
import play.api.mvc._
import play.api.libs.streams.ActorFlow
import scala.concurrent.ExecutionContext

object KitchenBroadcastActor {
  def props: Props = Props[KitchenBroadcastActor]()
  case class Join(client: ActorRef)
  case class Leave(client: ActorRef)
  case class Broadcast(message: JsValue)
}

class KitchenBroadcastActor extends Actor {
  import KitchenBroadcastActor._
  private var clients: Set[ActorRef] = Set.empty
  def receive: Receive = {
    case Join(client)    => clients += client
    case Leave(client)   => clients -= client
    case Broadcast(msg)  => clients.foreach(_ ! msg)
  }
}

@Singleton
class KitchenWebSocket @Inject()(
  cc: ControllerComponents,
  implicit val system: ActorSystem
)(implicit ec: ExecutionContext, mat: Materializer) extends AbstractController(cc) {

  private val broadcastActor: ActorRef =
    system.actorOf(KitchenBroadcastActor.props, "kitchen-broadcast")

  def broadcastUpdate(msg: JsValue): Unit = {
    broadcastActor ! KitchenBroadcastActor.Broadcast(msg)
  }

  def socket: WebSocket = WebSocket.accept[JsValue, JsValue] { _ =>
    ActorFlow.actorRef { clientActor =>
      KitchenWebSocketActor.props(clientActor, broadcastActor)
    }
  }
}

object KitchenWebSocketActor {
  def props(clientActor: ActorRef, broadcastActor: ActorRef): Props =
    Props(new KitchenWebSocketActor(clientActor, broadcastActor))
}

class KitchenWebSocketActor(clientActor: ActorRef, broadcastActor: ActorRef) extends Actor {
  import KitchenBroadcastActor._
  override def preStart(): Unit = broadcastActor ! Join(self)
  override def postStop(): Unit  = broadcastActor ! Leave(self)
  def receive: Receive = {
    case msg: JsValue => clientActor ! msg
    case _            =>
  }
}
