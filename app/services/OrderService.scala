package services

import javax.inject.{Inject, Singleton}
import models._
import models.Tables._
import slick.jdbc.H2Profile.api._
import scala.concurrent.{ExecutionContext, Future}
import play.api.db.slick.DatabaseConfigProvider
import java.sql.Timestamp
import java.time.Instant

@Singleton
class OrderService @Inject()(dbConfigProvider: DatabaseConfigProvider)(implicit ec: ExecutionContext) {
  private val dbConfig = dbConfigProvider.get[slick.jdbc.JdbcProfile]
  import dbConfig._
  private val db = dbConfig.db

  def createOrder(cashierId: Long, tableNumber: Option[Int], items: Seq[(Long, Int, Option[String])]): Future[OrderWithItems] = {
    val now = new Timestamp(System.currentTimeMillis())
    val order = Order(None, cashierId, OrderStatus.Active, tableNumber, createdAt = now)

    val action = for {
      savedOrder <- (orders returning orders.map(_.id) into ((o, id) => o.copy(id = Some(id)))) += order
      orderItemsSeq <- DBIO.sequence(items.map { case (menuItemId, qty, notes) =>
        val oi = OrderItem(None, savedOrder.id.get, menuItemId, qty, notes, prepared = false, createdAt = now)
        (orderItems returning orderItems.map(_.id) into ((oi2, id) => oi2.copy(id = Some(id)))) += oi
      })
      itemsWithMenu <- DBIO.sequence(orderItemsSeq.map { oi =>
        menuItems.filter(_.id === oi.menuItemId).result.head.map(mi =>
          OrderItemWithMenuItem(oi, mi)
        )
      })
    } yield OrderWithItems(savedOrder, itemsWithMenu)

    db.run(action.transactionally)
  }

  def addItemsToOrder(orderId: Long, items: Seq[(Long, Int, Option[String])]): Future[Seq[OrderItemWithMenuItem]] = {
    val now = new Timestamp(System.currentTimeMillis())
    val action = for {
      _ <- orders.filter(o => o.id === orderId && o.status === OrderStatus.Active).result.headOption.flatMap {
        case None => DBIO.failed(new NoSuchElementException(s"Active order $orderId not found"))
        case _ => DBIO.successful(())
      }
      orderItemsSeq <- DBIO.sequence(items.map { case (menuItemId, qty, notes) =>
        val oi = OrderItem(None, orderId, menuItemId, qty, notes, prepared = false, createdAt = now)
        (orderItems returning orderItems.map(_.id) into ((oi2, id) => oi2.copy(id = Some(id)))) += oi
      })
      itemsWithMenu <- DBIO.sequence(orderItemsSeq.map { oi =>
        menuItems.filter(_.id === oi.menuItemId).result.head.map(mi =>
          OrderItemWithMenuItem(oi, mi)
        )
      })
    } yield itemsWithMenu

    db.run(action.transactionally)
  }

  def getOrderWithItems(orderId: Long): Future[Option[OrderWithItems]] = {
    val query = for {
      order <- orders.filter(_.id === orderId)
      oi    <- orderItems.filter(_.orderId === order.id)
      mi    <- menuItems.filter(_.id === oi.menuItemId)
    } yield (order, oi, mi)

    db.run(query.result).map { rows =>
      rows.groupBy(_._1).headOption.map { case (order, tuples) =>
        OrderWithItems(order, tuples.map(t => OrderItemWithMenuItem(t._2, t._3)))
      }
    }
  }

  def listActiveOrders: Future[Seq[OrderWithItemsAndCashier]] = {
    val query = for {
      order  <- orders.filter(_.status === OrderStatus.Active).sortBy(_.createdAt.desc)
      cashier <- users.filter(_.id === order.cashierId)
      oi     <- orderItems.filter(_.orderId === order.id)
      mi     <- menuItems.filter(_.id === oi.menuItemId)
    } yield (order, cashier, oi, mi)

    db.run(query.result).map { rows =>
      rows.groupBy(r => (r._1, r._2)).map { case ((order, cashier), tuples) =>
        OrderWithItemsAndCashier(
          order,
          tuples.map(t => OrderItemWithMenuItem(t._3, t._4)),
          cashier.username
        )
      }.toSeq.sortBy(-_.order.createdAt.getTime)
    }
  }

  def closeOrder(orderId: Long): Future[Int] = {
    val now = new Timestamp(System.currentTimeMillis())
    db.run(orders.filter(o => o.id === orderId && o.status === OrderStatus.Active)
      .map(o => (o.status, o.closedAt))
      .update((OrderStatus.Closed, Some(now))))
  }

  def cancelOrder(orderId: Long): Future[Int] = {
    val now = new Timestamp(System.currentTimeMillis())
    db.run(orders.filter(o => o.id === orderId && o.status === OrderStatus.Active)
      .map(o => (o.status, o.closedAt))
      .update((OrderStatus.Cancelled, Some(now))))
  }

  def getClosedOrdersSince(since: Timestamp): Future[Seq[OrderWithItemsAndCashier]] = {
    val query = for {
      order  <- orders.filter(o => o.status === OrderStatus.Closed && o.closedAt >= since).sortBy(_.closedAt.desc)
      cashier <- users.filter(_.id === order.cashierId)
      oi     <- orderItems.filter(_.orderId === order.id)
      mi     <- menuItems.filter(_.id === oi.menuItemId)
    } yield (order, cashier, oi, mi)

    db.run(query.result).map { rows =>
      rows.groupBy(r => (r._1, r._2)).map { case ((order, cashier), tuples) =>
        OrderWithItemsAndCashier(
          order,
          tuples.map(t => OrderItemWithMenuItem(t._3, t._4)),
          cashier.username
        )
      }.toSeq.sortBy(-_.order.closedAt.getOrElse(new Timestamp(0L)).getTime)
    }
  }
}
