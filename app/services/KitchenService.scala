package services

import javax.inject.{Inject, Singleton}
import models._
import models.Tables._
import slick.jdbc.H2Profile.api._
import scala.concurrent.{ExecutionContext, Future}
import play.api.db.slick.DatabaseConfigProvider

@Singleton
class KitchenService @Inject()(dbConfigProvider: DatabaseConfigProvider)(implicit ec: ExecutionContext) {
  private val dbConfig = dbConfigProvider.get[slick.jdbc.JdbcProfile]
  import dbConfig._
  private val db = dbConfig.db

  def getTickets: Future[Seq[KitchenTicket]] = {
    val query = for {
      order <- orders.filter(_.status === OrderStatus.Active).sortBy(_.createdAt.asc)
      oi    <- orderItems.filter(i => i.orderId === order.id && !i.prepared)
      mi    <- menuItems.filter(_.id === oi.menuItemId)
    } yield (order, oi, mi)

    db.run(query.result).map { rows =>
      rows.groupBy(_._1).map { case (order, tuples) =>
        KitchenTicket(
          orderId      = order.id.get,
          tableNumber  = order.tableNumber,
          orderCreated = order.createdAt,
          items        = tuples.map { case (_, oi, mi) =>
            KitchenTicketItem(oi.id.get, mi.name, oi.quantity, oi.notes, oi.prepared)
          }
        )
      }.toSeq.sortBy(_.orderCreated.getTime)
    }
  }

  def markItemPrepared(orderItemId: Long): Future[Int] =
    db.run(orderItems.filter(_.id === orderItemId).map(_.prepared).update(true))

  def allItemsPrepared(orderId: Long): Future[Boolean] =
    db.run(orderItems.filter(i => i.orderId === orderId && !i.prepared).result).map(_.isEmpty)

  def getAllUnpreparedCount: Future[Int] =
    db.run(orderItems.filter(i => !i.prepared).length.result)
}
