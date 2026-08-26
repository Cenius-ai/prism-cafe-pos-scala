package controllers

import javax.inject.{Inject, Singleton}
import play.api.mvc._
import play.api.data._
import play.api.data.Forms._
import services.AuthService
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class AuthController @Inject()(
  cc: ControllerComponents,
  authService: AuthService
)(implicit ec: ExecutionContext) extends AbstractController(cc) {

  val loginForm = Form(tuple(
    "email"    -> nonEmptyText,
    "password" -> nonEmptyText
  ))

  def loginPage = Action { implicit request =>
    request.session.get("userId") match {
      case Some(_) => Redirect(routes.HomeController.index)
      case None    => Ok(views.html.login(loginForm))
    }
  }

  def login = Action.async { implicit request =>
    loginForm.bindFromRequest().fold(
      formWithErrors => Future.successful(BadRequest(views.html.login(formWithErrors))),
      { case (email, password) =>
        authService.authenticate(email, password).map {
          case Some(user) =>
            val homeRoute = user.role match {
              case "admin"   => routes.HomeController.index.url
              case "kitchen" => routes.KitchenController.display.url
              case _         => routes.CashierController.dashboard.url
            }
            Redirect(homeRoute)
              .withSession(
                "userId"    -> user.id.get.toString,
                "username"  -> user.username,
                "userEmail" -> user.email,
                "userRole"  -> user.role
              )
              .flashing("success" -> s"Welcome back, ${user.username}!")
          case None =>
            Unauthorized(views.html.login(
              loginForm.withGlobalError("Invalid email or password.")
            ))
        }
      }
    )
  }

  def logout = Action { implicit request =>
    Redirect(routes.AuthController.loginPage)
      .withNewSession
      .flashing("info" -> "You have been logged out.")
  }
}
