package models

import java.sql.Timestamp

case class MenuCategory(
  id:        Option[Long],
  name:      String,
  sortOrder: Int = 0,
  createdAt: Timestamp = new Timestamp(System.currentTimeMillis())
)

case class MenuCategoryWithItems(
  category: MenuCategory,
  items:    Seq[MenuItem]
)
