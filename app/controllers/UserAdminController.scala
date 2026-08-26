package controllers

import javax.inject.{Inject, Singleton}
import play.api.mvc._
import play.api.data._
import play.api.data.Forms._
import services.AuthService
import scala.concurrent.{ExecutionContext, Future}
import models.UserRoles

@Singleton
class UserAdminController @Inject()(
  cc: ControllerComponents,
  secureAction: SecureAction,
  authService: AuthService
)(implicit ec: ExecutionContext) extends AbstractController(cc) {

  private def adminOnly[A](request: UserRequest[A]): Boolean =
    request.user.role == "admin"

  def listUsers = secureAction.async { implicit request =>
    if (!adminOnly(request)) {
      Future.successful(Redirect(routes.AuthController.loginPage)
        .flashing("error" -> "Admin access required."))
    } else {
      authService.listUsers.map { users =>
        Ok(views.html.adminUsers(users, request.user))
      }
    }
  }

  val userForm = Form(tuple(
    "username" -> nonEmptyText(3, 64),
    "email"    -> email,
    "password" -> nonEmptyText(4, 128),
    "role"     -> nonEmptyText.verifying("Invalid role", r => UserRoles.all.contains(r))
  ))

  def createUser = secureAction.async { implicit request =>
    if (!adminOnly(request)) {
      Future.successful(Forbidden("Admin access required."))
    } else {
      userForm.bindFromRequest().fold(
        _ => Future.successful(BadRequest("Invalid form data.")),
        { case (username, email, password, role) =>
          authService.createUser(username, email, password, role).map { _ =>
            Redirect(routes.UserAdminController.listUsers)
              .flashing("success" -> s"User $username created.")
          }
        }
      )
    }
  }

  val editUserForm = Form(tuple(
    "username" -> nonEmptyText(3, 64),
    "email"    -> email,
    "role"     -> nonEmptyText.verifying("Invalid role", r => UserRoles.all.contains(r)),
    "password" -> optional(text(4, 128))
  ))

  def updateUser(userId: Long) = secureAction.async { implicit request =>
    if (!adminOnly(request)) {
      Future.successful(Forbidden("Admin access required."))
    } else {
      editUserForm.bindFromRequest().fold(
        _ => Future.successful(BadRequest("Invalid form data.")),
        { case (username, email, role, password) =>
          authService.updateUser(userId, username, email, role, password).map { _ =>
            Redirect(routes.UserAdminController.listUsers)
              .flashing("success" -> s"User $username updated.")
          }
        }
      )
    }
  }

  def deleteUser(userId: Long) = secureAction.async { implicit request =>
    if (!adminOnly(request)) {
      Future.successful(Forbidden("Admin access required."))
    } else {
      authService.deleteUser(userId).map { _ =>
        Redirect(routes.UserAdminController.listUsers)
          .flashing("success" -> "User deleted.")
      }
    }
  }
}
