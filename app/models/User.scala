package models

import java.sql.Timestamp

case class User(
  id:           Option[Long],
  username:     String,
  email:        String,
  passwordHash: String,
  role:         String,
  createdAt:    Timestamp = new Timestamp(System.currentTimeMillis())
)

object UserRoles {
  val Cashier = "cashier"
  val Kitchen = "kitchen"
  val Admin   = "admin"

  val all = Seq(Cashier, Kitchen, Admin)
}
