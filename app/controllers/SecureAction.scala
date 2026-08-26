package controllers

import javax.inject.Inject
import models.User
import play.api.mvc._
import scala.concurrent.{ExecutionContext, Future}

class UserRequest[A](val user: User, request: Request[A]) extends WrappedRequest[A](request)

class SecureAction @Inject()(val parser: BodyParsers.Default)(implicit val executionContext: ExecutionContext)
  extends ActionBuilder[UserRequest, AnyContent] with ActionRefiner[Request, UserRequest] {

  override protected def refine[A](request: Request[A]): Future[Either[Result, UserRequest[A]]] = {
    request.session.get("userId") match {
      case Some(userIdStr) =>
        try {
          val id = userIdStr.toLong
          request.session.get("userRole") match {
            case Some(role) =>
              val user = User(Some(id), request.session.get("username").getOrElse(""),
                request.session.get("userEmail").getOrElse(""), "", role)
              Future.successful(Right(new UserRequest(user, request)))
            case None =>
              Future.successful(Left(Results.Redirect("/login").withNewSession.flashing("error" -> "Session expired.")))
          }
        } catch {
          case _: NumberFormatException =>
            Future.successful(Left(Results.Redirect("/login").withNewSession))
        }
      case None =>
        Future.successful(Left(Results.Redirect("/login").withNewSession.flashing("info" -> "Please log in to continue.")))
    }
  }
}

object RoleAction {
  def apply(role: String, secureAction: SecureAction)(implicit ec: ExecutionContext): ActionBuilder[UserRequest, AnyContent] = {
    secureAction andThen new ActionFilter[UserRequest] {
      override protected def filter[A](request: UserRequest[A]): Future[Option[Result]] = {
        if (request.user.role == role || request.user.role == "admin") {
          Future.successful(None)
        } else {
          Future.successful(Some(Results.Redirect("/login").flashing("error" -> s"Access denied. $role role required.")))
        }
      }
      override protected def executionContext: ExecutionContext = ec
    }
  }
}
