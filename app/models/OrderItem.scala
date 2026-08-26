package models

import java.sql.Timestamp

case class OrderItem(
  id:         Option[Long],
  orderId:    Long,
  menuItemId: Long,
  quantity:   Int = 1,
  notes:      Option[String] = None,
  prepared:   Boolean = false,
  createdAt:  Timestamp = new Timestamp(System.currentTimeMillis())
)

case class OrderItemWithMenuItem(
  orderItem: OrderItem,
  menuItem:  MenuItem
)

case class KitchenTicket(
  orderId:      Long,
  tableNumber:  Option[Int],
  orderCreated: Timestamp,
  items:        Seq[KitchenTicketItem]
)

case class KitchenTicketItem(
  orderItemId: Long,
  itemName:    String,
  quantity:    Int,
  notes:       Option[String],
  prepared:    Boolean
)
