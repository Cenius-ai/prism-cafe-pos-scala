package services

import javax.inject.{Inject, Singleton}
import at.favre.lib.crypto.bcrypt.BCrypt
import models._
import models.Tables._
import slick.jdbc.H2Profile.api._
import scala.concurrent.{ExecutionContext, Future}
import play.api.db.slick.DatabaseConfigProvider

@Singleton
class AuthService @Inject()(dbConfigProvider: DatabaseConfigProvider)(implicit ec: ExecutionContext) {
  private val dbConfig = dbConfigProvider.get[slick.jdbc.JdbcProfile]
  import dbConfig._
  private val db = dbConfig.db

  private val verifier = BCrypt.verifyer()
  private val hasher   = BCrypt.withDefaults()

  def authenticate(email: String, password: String): Future[Option[User]] = {
    db.run(users.filter(u => u.email === email || u.username === email).result.headOption).map {
      case Some(user) =>
        val result = verifier.verify(password.toCharArray, user.passwordHash)
        if (result.verified) Some(user) else None
      case None => None
    }
  }

  def hashPassword(plain: String): String =
    hasher.hashToString(12, plain.toCharArray)

  def createUser(username: String, email: String, password: String, role: String): Future[User] = {
    val pwHash = hashPassword(password)
    val user = User(None, username, email, pwHash, role)
    val action = (users returning users.map(_.id) into ((u, id) => u.copy(id = Some(id)))) += user
    db.run(action)
  }

  def getUserById(id: Long): Future[Option[User]] =
    db.run(users.filter(_.id === id).result.headOption)

  def listUsers: Future[Seq[User]] =
    db.run(users.sortBy(_.username).result)

  def updateUser(id: Long, username: String, email: String, role: String, password: Option[String]): Future[Int] = {
    val baseUpdate = users.filter(_.id === id)
      .map(u => (u.username, u.email, u.role))
      .update((username, email, role))

    password match {
      case Some(pw) =>
        val pwHash = hashPassword(pw)
        db.run(users.filter(_.id === id).map(_.passwordHash).update(pwHash).flatMap(_ => baseUpdate))
      case None =>
        db.run(baseUpdate)
    }
  }

  def deleteUser(id: Long): Future[Int] =
    db.run(users.filter(_.id === id).delete)
}
