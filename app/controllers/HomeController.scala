package controllers

import javax.inject.{Inject, Singleton}
import play.api.mvc._
import scala.concurrent.ExecutionContext

@Singleton
class HomeController @Inject()(
  cc: ControllerComponents,
  secureAction: SecureAction
)(implicit ec: ExecutionContext) extends AbstractController(cc) {

  def index = secureAction { implicit request =>
    request.user.role match {
      case "kitchen" => Redirect(routes.KitchenController.display)
      case "admin"   => Redirect(routes.CashierController.dashboard)
      case _         => Redirect(routes.CashierController.dashboard)
    }
  }
}
