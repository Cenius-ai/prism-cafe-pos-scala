package models

import java.sql.Timestamp
import java.time.Instant
import slick.jdbc.H2Profile.api._
import slick.lifted.Tag

class UsersTable(tag: Tag) extends Table[User](tag, "users") {
  def id           = column[Long]("id", O.PrimaryKey, O.AutoInc)
  def username     = column[String]("username")
  def email        = column[String]("email")
  def passwordHash = column[String]("password_hash")
  def role         = column[String]("role")
  def createdAt    = column[Timestamp]("created_at")

  def * = (id.?, username, email, passwordHash, role, createdAt) <> (
    (User.apply _).tupled, User.unapply
  )
}

class MenuCategoriesTable(tag: Tag) extends Table[MenuCategory](tag, "menu_categories") {
  def id        = column[Long]("id", O.PrimaryKey, O.AutoInc)
  def name      = column[String]("name")
  def sortOrder = column[Int]("sort_order")
  def createdAt = column[Timestamp]("created_at")

  def * = (id.?, name, sortOrder, createdAt) <> (
    (MenuCategory.apply _).tupled, MenuCategory.unapply
  )
}

class MenuItemsTable(tag: Tag) extends Table[MenuItem](tag, "menu_items") {
  def id          = column[Long]("id", O.PrimaryKey, O.AutoInc)
  def categoryId  = column[Long]("category_id")
  def name        = column[String]("name")
  def description = column[String]("description")
  def priceCents  = column[Int]("price_cents")
  def imageUrl    = column[Option[String]]("image_url")
  def active      = column[Boolean]("active")
  def sortOrder   = column[Int]("sort_order")
  def createdAt   = column[Timestamp]("created_at")

  def category = foreignKey("fk_menu_item_category", categoryId, TableQuery[MenuCategoriesTable])(_.id, onDelete = ForeignKeyAction.Cascade)

  def * = (id.?, categoryId, name, description, priceCents, imageUrl, active, sortOrder, createdAt) <> (
    (MenuItem.apply _).tupled, MenuItem.unapply
  )
}

class OrdersTable(tag: Tag) extends Table[Order](tag, "orders") {
  def id          = column[Long]("id", O.PrimaryKey, O.AutoInc)
  def cashierId   = column[Long]("cashier_id")
  def status      = column[String]("status")
  def tableNumber = column[Option[Int]]("table_number")
  def createdAt   = column[Timestamp]("created_at")
  def closedAt    = column[Option[Timestamp]]("closed_at")

  def cashier = foreignKey("fk_order_cashier", cashierId, TableQuery[UsersTable])(_.id)

  def * = (id.?, cashierId, status, tableNumber, createdAt, closedAt) <> (
    (Order.apply _).tupled, Order.unapply
  )
}

class OrderItemsTable(tag: Tag) extends Table[OrderItem](tag, "order_items") {
  def id         = column[Long]("id", O.PrimaryKey, O.AutoInc)
  def orderId    = column[Long]("order_id")
  def menuItemId = column[Long]("menu_item_id")
  def quantity   = column[Int]("quantity")
  def notes      = column[Option[String]]("notes")
  def prepared   = column[Boolean]("prepared")
  def createdAt  = column[Timestamp]("created_at")

  def order    = foreignKey("fk_oi_order", orderId, TableQuery[OrdersTable])(_.id, onDelete = ForeignKeyAction.Cascade)
  def menuItem = foreignKey("fk_oi_menu_item", menuItemId, TableQuery[MenuItemsTable])(_.id)

  def * = (id.?, orderId, menuItemId, quantity, notes, prepared, createdAt) <> (
    (OrderItem.apply _).tupled, OrderItem.unapply
  )
}

object Tables {
  val users          = TableQuery[UsersTable]
  val menuCategories = TableQuery[MenuCategoriesTable]
  val menuItems      = TableQuery[MenuItemsTable]
  val orders         = TableQuery[OrdersTable]
  val orderItems     = TableQuery[OrderItemsTable]
}
