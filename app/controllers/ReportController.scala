package controllers

import javax.inject.{Inject, Singleton}
import play.api.mvc._
import services.ReportService
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class ReportController @Inject()(
  cc: ControllerComponents,
  secureAction: SecureAction,
  reportService: ReportService
)(implicit ec: ExecutionContext) extends AbstractController(cc) {

  def report = secureAction.async { implicit request =>
    if (request.user.role != "admin") {
      Future.successful(Redirect(routes.AuthController.loginPage)
        .flashing("error" -> "Admin access required."))
    } else {
      reportService.getDailySales(30).map { sales =>
        Ok(views.html.report(sales, request.user))
      }
    }
  }
}
