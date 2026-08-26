package controllers

import javax.inject.{Inject, Singleton}
import play.api.mvc._
import play.api.libs.json._
import services.KitchenService
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class KitchenController @Inject()(
  cc: ControllerComponents,
  secureAction: SecureAction,
  kitchenService: KitchenService
)(implicit ec: ExecutionContext) extends AbstractController(cc) {

  def display = secureAction.async { implicit request =>
    if (request.user.role != "kitchen" && request.user.role != "admin") {
      Future.successful(Redirect(routes.AuthController.loginPage)
        .flashing("error" -> "Kitchen access required."))
    } else {
      kitchenService.getTickets.map { tickets =>
        Ok(views.html.kitchen(tickets, request.user))
      }
    }
  }

  def getTickets = secureAction.async { implicit request =>
    if (request.user.role != "kitchen" && request.user.role != "admin") {
      Future.successful(Forbidden("Kitchen access required."))
    } else {
      kitchenService.getTickets.map { tickets =>
        Ok(Json.toJson(tickets.map { t =>
          Json.obj(
            "orderId"     -> t.orderId,
            "tableNumber" -> t.tableNumber,
            "created"     -> t.orderCreated.toString,
            "items"       -> t.items.map { i =>
              Json.obj(
                "id"       -> i.orderItemId,
                "name"     -> i.itemName,
                "qty"      -> i.quantity,
                "notes"    -> i.notes,
                "prepared" -> i.prepared
              )
            }
          )
        }))
      }
    }
  }

  def markPrepared(orderItemId: Long) = secureAction.async { implicit request =>
    if (request.user.role != "kitchen" && request.user.role != "admin") {
      Future.successful(Forbidden("Kitchen access required."))
    } else {
      kitchenService.markItemPrepared(orderItemId).map { n =>
        if (n > 0) Ok(Json.obj("status" -> "prepared"))
        else NotFound(Json.obj("error" -> "Item not found"))
      }
    }
  }
}
