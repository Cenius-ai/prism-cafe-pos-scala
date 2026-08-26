package controllers

import javax.inject.{Inject, Singleton}
import play.api.mvc._
import play.api.data._
import play.api.data.Forms._
import services.MenuService
import models.MenuItemForm
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class MenuAdminController @Inject()(
  cc: ControllerComponents,
  secureAction: SecureAction,
  menuService: MenuService
)(implicit ec: ExecutionContext) extends AbstractController(cc) {

  private def adminOnly[A](request: UserRequest[A]): Boolean =
    request.user.role == "admin"

  def list = secureAction.async { implicit request =>
    if (!adminOnly(request)) {
      Future.successful(Redirect(routes.AuthController.loginPage)
        .flashing("error" -> "Admin access required."))
    } else {
      menuService.listCategoriesWithItems.map { cats =>
        Ok(views.html.adminMenu(cats, request.user))
      }
    }
  }

  val categoryForm = Form(single("name" -> nonEmptyText(1, 128)))

  def createCategory = secureAction.async { implicit request =>
    if (!adminOnly(request)) Future.successful(Forbidden("Admin access required."))
    else {
      categoryForm.bindFromRequest().fold(
        _ => Future.successful(Redirect(routes.MenuAdminController.list).flashing("error" -> "Invalid category name.")),
        name => menuService.createCategory(name).map { _ =>
          Redirect(routes.MenuAdminController.list).flashing("success" -> s"Category '$name' created.")
        }
      )
    }
  }

  def updateCategory(id: Long) = secureAction.async { implicit request =>
    if (!adminOnly(request)) Future.successful(Forbidden("Admin access required."))
    else {
      val form = Form(tuple("name" -> nonEmptyText, "sortOrder" -> number))
      form.bindFromRequest().fold(
        _ => Future.successful(Redirect(routes.MenuAdminController.list).flashing("error" -> "Invalid data.")),
        { case (name, sortOrder) =>
          menuService.updateCategory(id, name, sortOrder).map { _ =>
            Redirect(routes.MenuAdminController.list).flashing("success" -> "Category updated.")
          }
        }
      )
    }
  }

  def deleteCategory(id: Long) = secureAction.async { implicit request =>
    if (!adminOnly(request)) Future.successful(Forbidden("Admin access required."))
    else {
      menuService.deleteCategory(id).map { _ =>
        Redirect(routes.MenuAdminController.list).flashing("success" -> "Category deleted.")
      }
    }
  }

  val itemForm = Form(mapping(
    "name"        -> nonEmptyText(1, 256),
    "description" -> text,
    "priceCents"  -> number(min = 0),
    "categoryId"  -> longNumber,
    "imageUrl"    -> optional(text),
    "active"      -> boolean
  )(MenuItemForm.apply)(MenuItemForm.unapply))

  def createItem = secureAction.async { implicit request =>
    if (!adminOnly(request)) Future.successful(Forbidden("Admin access required."))
    else {
      itemForm.bindFromRequest().fold(
        _ => Future.successful(Redirect(routes.MenuAdminController.list).flashing("error" -> "Invalid item data.")),
        form => menuService.createItem(form).map { _ =>
          Redirect(routes.MenuAdminController.list).flashing("success" -> s"Item '${form.name}' created.")
        }
      )
    }
  }

  def updateItem(id: Long) = secureAction.async { implicit request =>
    if (!adminOnly(request)) Future.successful(Forbidden("Admin access required."))
    else {
      itemForm.bindFromRequest().fold(
        _ => Future.successful(Redirect(routes.MenuAdminController.list).flashing("error" -> "Invalid item data.")),
        form => menuService.updateItem(id, form).map { _ =>
          Redirect(routes.MenuAdminController.list).flashing("success" -> "Item updated.")
        }
      )
    }
  }

  def deleteItem(id: Long) = secureAction.async { implicit request =>
    if (!adminOnly(request)) Future.successful(Forbidden("Admin access required."))
    else {
      menuService.deleteItem(id).map { _ =>
        Redirect(routes.MenuAdminController.list).flashing("success" -> "Item deleted.")
      }
    }
  }
}
