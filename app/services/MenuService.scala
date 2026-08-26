package services

import javax.inject.{Inject, Singleton}
import models._
import models.Tables._
import slick.jdbc.H2Profile.api._
import scala.concurrent.{ExecutionContext, Future}
import play.api.db.slick.DatabaseConfigProvider

@Singleton
class MenuService @Inject()(dbConfigProvider: DatabaseConfigProvider)(implicit ec: ExecutionContext) {
  private val dbConfig = dbConfigProvider.get[slick.jdbc.JdbcProfile]
  import dbConfig._
  private val db = dbConfig.db

  def listCategories: Future[Seq[MenuCategory]] =
    db.run(menuCategories.sortBy(_.sortOrder).result)

  def listCategoriesWithItems: Future[Seq[MenuCategoryWithItems]] = {
    // Slick monadic join with sortBy on both sides causes "unreachable reference" error
    // Workaround: do the join without inner sort, sort afterward in-memory
    val query = for {
      cat   <- menuCategories
      item  <- menuItems if item.categoryId === cat.id && item.active
    } yield (cat, item)

    db.run(query.sortBy(_._1.sortOrder).result).map { rows =>
      rows.groupBy(_._1).map { case (cat, pairs) =>
        MenuCategoryWithItems(cat, pairs.map(_._2).sortBy(_.sortOrder))
      }.toSeq.sortBy(_.category.sortOrder)
    }
  }

  def listActiveItems: Future[Seq[MenuItem]] =
    db.run(menuItems.filter(_.active).sortBy(i => (i.categoryId, i.sortOrder)).result)

  def getItem(id: Long): Future[Option[MenuItem]] =
    db.run(menuItems.filter(_.id === id).result.headOption)

  def getCategory(id: Long): Future[Option[MenuCategory]] =
    db.run(menuCategories.filter(_.id === id).result.headOption)

  def createCategory(name: String): Future[MenuCategory] = {
    val insertAction = (menuCategories returning menuCategories.map(_.id)
      into ((cat, id) => cat.copy(id = Some(id)))
    ) += MenuCategory(None, name, sortOrder = 0)
    db.run(insertAction)
  }

  def updateCategory(id: Long, name: String, sortOrder: Int): Future[Int] =
    db.run(menuCategories.filter(_.id === id)
      .map(c => (c.name, c.sortOrder))
      .update((name, sortOrder)))

  def deleteCategory(id: Long): Future[Int] =
    db.run(menuCategories.filter(_.id === id).delete)

  def createItem(form: MenuItemForm): Future[MenuItem] = {
    val item = MenuItem(None, form.categoryId, form.name, form.description,
      form.priceCents, form.imageUrl, form.active, sortOrder = 0)
    val insertAction = (menuItems returning menuItems.map(_.id)
      into ((mi, id) => mi.copy(id = Some(id)))
    ) += item
    db.run(insertAction)
  }

  def updateItem(id: Long, form: MenuItemForm): Future[Int] =
    db.run(menuItems.filter(_.id === id)
      .map(i => (i.name, i.description, i.priceCents, i.categoryId, i.imageUrl, i.active))
      .update((form.name, form.description, form.priceCents, form.categoryId, form.imageUrl, form.active)))

  def deleteItem(id: Long): Future[Int] =
    db.run(menuItems.filter(_.id === id).delete)
}
