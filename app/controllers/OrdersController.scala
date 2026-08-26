package controllers

import javax.inject.{Inject, Singleton}
import play.api.mvc._
import play.api.libs.json._
import services.OrderService
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class OrdersController @Inject()(
  cc: ControllerComponents,
  secureAction: SecureAction,
  orderService: OrderService
)(implicit ec: ExecutionContext) extends AbstractController(cc) {

  def listActive = secureAction.async { implicit request =>
    if (request.user.role != "cashier" && request.user.role != "admin") {
      Future.successful(Redirect(routes.AuthController.loginPage)
        .flashing("error" -> "Cashier access required."))
    } else {
      orderService.listActiveOrders.map { orders =>
        Ok(views.html.activeOrders(orders, request.user))
      }
    }
  }

  def viewOrder(orderId: Long) = secureAction.async { implicit request =>
    orderService.getOrderWithItems(orderId).map {
      case Some(order) => Ok(Json.obj(
        "id"       -> order.order.id,
        "status"   -> order.order.status,
        "table"    -> order.order.tableNumber,
        "created"  -> order.order.createdAt.toString,
        "items"    -> order.items.map { i =>
          Json.obj(
            "id"       -> i.orderItem.id,
            "name"     -> i.menuItem.name,
            "qty"      -> i.orderItem.quantity,
            "price"    -> i.menuItem.priceCents,
            "notes"    -> i.orderItem.notes,
            "prepared" -> i.orderItem.prepared
          )
        }
      ))
      case None => NotFound(Json.obj("error" -> "Order not found"))
    }
  }

  def addItems(orderId: Long) = secureAction.async { implicit request =>
    if (request.user.role != "cashier" && request.user.role != "admin") {
      Future.successful(Forbidden("Cashier access required."))
    } else {
      request.body.asJson match {
        case Some(json) =>
          val items = (json \ "items").as[Seq[JsObject]].map { obj =>
            val id = (obj \ "id").as[Long]
            val qty = (obj \ "qty").asOpt[Int].getOrElse(1)
            val notes = (obj \ "notes").asOpt[String]
            (id, qty, notes)
          }
          orderService.addItemsToOrder(orderId, items).map { added =>
            Ok(Json.obj("added" -> added.size))
          }.recover {
            case _: NoSuchElementException => NotFound(Json.obj("error" -> "Active order not found"))
          }
        case None => Future.successful(BadRequest(Json.obj("error" -> "Expected JSON body")))
      }
    }
  }

  def closeOrder(orderId: Long) = secureAction.async { implicit request =>
    if (request.user.role != "cashier" && request.user.role != "admin") {
      Future.successful(Forbidden("Cashier access required."))
    } else {
      orderService.closeOrder(orderId).map {
        case n if n > 0 => Ok(Json.obj("status" -> "closed"))
        case _          => NotFound(Json.obj("error" -> "Active order not found"))
      }
    }
  }

  def cancelOrder(orderId: Long) = secureAction.async { implicit request =>
    if (request.user.role != "cashier" && request.user.role != "admin") {
      Future.successful(Forbidden("Cashier access required."))
    } else {
      orderService.cancelOrder(orderId).map {
        case n if n > 0 => Ok(Json.obj("status" -> "cancelled"))
        case _          => NotFound(Json.obj("error" -> "Active order not found"))
      }
    }
  }
}
