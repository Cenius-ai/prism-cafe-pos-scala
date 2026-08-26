package controllers

import javax.inject.{Inject, Singleton}
import play.api.mvc._
import play.api.data._
import play.api.data.Forms._
import play.api.libs.json.{JsObject, Json}
import services.{MenuService, OrderService, KitchenService}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class CashierController @Inject()(
  cc: ControllerComponents,
  secureAction: SecureAction,
  menuService: MenuService,
  orderService: OrderService,
  kitchenService: KitchenService,
  kitchenWebSocket: KitchenWebSocket
)(implicit ec: ExecutionContext) extends AbstractController(cc) {

  def dashboard = secureAction.async { implicit request =>
    if (request.user.role != "cashier" && request.user.role != "admin") {
      Future.successful(Redirect(routes.AuthController.loginPage)
        .flashing("error" -> "Cashier access required."))
    } else {
      menuService.listCategoriesWithItems.map { cats =>
        Ok(views.html.cashierDashboard(cats, request.user))
      }
    }
  }

  def placeOrder = secureAction.async { implicit request =>
    if (request.user.role != "cashier" && request.user.role != "admin") {
      Future.successful(Forbidden("Cashier access required."))
    } else {
      val form = Form(tuple(
        "tableNumber" -> optional(number),
        "items"       -> text
      ))

      form.bindFromRequest().fold(
        _ => Future.successful(BadRequest("Invalid form data.")),
        { case (tableNumber, itemsJson) =>
          val parsed = Json.parse(itemsJson).as[Seq[JsObject]]
          val orderItems = parsed.map { obj =>
            val id = (obj \ "id").as[Long]
            val qty = (obj \ "qty").asOpt[Int].getOrElse(1)
            val notes = (obj \ "notes").asOpt[String]
            (id, qty, notes)
          }

          if (orderItems.isEmpty) {
            Future.successful(BadRequest("Order must contain at least one item."))
          } else {
            orderService.createOrder(request.user.id.get, tableNumber, orderItems).map { order =>
              val resp = Json.obj(
                "orderId"   -> order.order.id.get,
                "status"    -> order.order.status,
                "itemCount" -> order.items.size
              )
              // Broadcast new ticket to kitchen WebSocket clients
              kitchenWebSocket.broadcastUpdate(Json.obj(
                "type"      -> "new_order",
                "orderId"   -> order.order.id.get,
                "table"     -> order.order.tableNumber,
                "items"     -> order.items.map(i => Json.obj(
                  "name"  -> i.menuItem.name,
                  "qty"   -> i.orderItem.quantity,
                  "notes" -> i.orderItem.notes
                ))
              ))
              Ok(resp)
            }
          }
        }
      )
    }
  }
}
