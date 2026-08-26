package services

import javax.inject.{Inject, Singleton}
import models._
import models.Tables._
import slick.jdbc.H2Profile.api._
import scala.concurrent.{ExecutionContext, Future}
import play.api.db.slick.DatabaseConfigProvider
import java.sql.Timestamp

case class DailySales(day: String, orderCount: Int, totalCents: Long)

@Singleton
class ReportService @Inject()(dbConfigProvider: DatabaseConfigProvider)(implicit ec: ExecutionContext) {
  private val dbConfig = dbConfigProvider.get[slick.jdbc.JdbcProfile]
  import dbConfig._
  private val db = dbConfig.db

  def getDailySales(days: Int = 7): Future[Seq[DailySales]] = {
    val since = new Timestamp(System.currentTimeMillis() - days.toLong * 24 * 60 * 60 * 1000)

    val query = for {
      order <- orders.filter(o => o.status === OrderStatus.Closed && o.closedAt >= since)
      oi    <- orderItems.filter(_.orderId === order.id)
      mi    <- menuItems.filter(_.id === oi.menuItemId)
    } yield (order, oi, mi)

    db.run(query.result).map { rows =>
      rows.groupBy { case (order, _, _) =>
        order.closedAt.map(_.toLocalDateTime.toLocalDate.toString).getOrElse("unknown")
      }.map { case (day, tuples) =>
        val orderIds = tuples.map(_._1.id.get).distinct
        val totalCents = tuples.map { case (_, oi, mi) => oi.quantity.toLong * mi.priceCents.toLong }.sum
        DailySales(day, orderIds.size, totalCents)
      }.toSeq.sortBy(_.day)
    }
  }

  def getTotalStats: Future[(Int, Long)] = {
    val query = for {
      order <- orders.filter(_.status === OrderStatus.Closed)
      oi    <- orderItems.filter(_.orderId === order.id)
      mi    <- menuItems.filter(_.id === oi.menuItemId)
    } yield (order, oi, mi)

    db.run(query.result).map { rows =>
      val orderCount = rows.map(_._1.id.get).distinct.size
      val totalCents = rows.map { case (_, oi, mi) => oi.quantity.toLong * mi.priceCents.toLong }.sum
      (orderCount, totalCents)
    }
  }
}
