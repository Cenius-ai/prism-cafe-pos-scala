package models

import java.sql.Timestamp

case class MenuItem(
  id:          Option[Long],
  categoryId:  Long,
  name:        String,
  description: String,
  priceCents:  Int,
  imageUrl:    Option[String] = None,
  active:      Boolean = true,
  sortOrder:   Int = 0,
  createdAt:   Timestamp = new Timestamp(System.currentTimeMillis())
)

case class MenuItemForm(
  name:        String,
  description: String,
  priceCents:  Int,
  categoryId:  Long,
  imageUrl:    Option[String] = None,
  active:      Boolean = true
)
