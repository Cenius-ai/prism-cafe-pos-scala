package models

import java.sql.Timestamp

case class Order(
  id:          Option[Long],
  cashierId:   Long,
  status:      String = "active",
  tableNumber: Option[Int] = None,
  createdAt:   Timestamp = new Timestamp(System.currentTimeMillis()),
  closedAt:    Option[Timestamp] = None
)

object OrderStatus {
  val Active    = "active"
  val Closed    = "closed"
  val Cancelled = "cancelled"

  val all = Seq(Active, Closed, Cancelled)
}

case class OrderWithItems(
  order: Order,
  items: Seq[OrderItemWithMenuItem]
)

case class OrderWithItemsAndCashier(
  order:        Order,
  items:        Seq[OrderItemWithMenuItem],
  cashierName:  String
)
