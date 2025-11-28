package model

import play.api.libs.json._

/**
 * Trait for exportable data types.
 */
trait Exportable {
  /**
   * Exports the object as a JSON string.
   * @return JSON string representation
   */
  def toJson(): String
}

/**
 * A log for tracking a list of food items (meals) of type T.
 * Provides methods to add, remove, sort, group, and export items.
 * Implements Iterable[T] for easy iteration.
 *
 * @tparam T the type of FoodItem stored in the log
 */
class MealLog[T <: FoodItem] extends Iterable[T] with Exportable {
  /**
   * The list of food items in the log. Most recent items are at the end of the vector.
   * Immutable for safety; use add/remove methods to modify.
   */
  private var items: Vector[T] = Vector.empty

  /**
   * Adds a food item to the log.
   * Amortized O(1).
   * @param item the food item to add
   */
  def addItem(item: T): Unit = {
    items = items :+ item
  }

  /**
   * Removes the first occurrence of a food item from the log.
   * O(n) complexity.
   * @param item the food item to remove
   */
  def removeItem(item: T): Unit = {
    val idx = items.indexOf(item)
    if (idx >= 0) items = items.patch(idx, Nil, 1)
  }

  /**
   * Clears all items from the log.
   * O(1) complexity.
   */
  def clearLog(): Unit = {
    items = Vector.empty
  }

  /**
   * Returns a read-only list of all food items in the log, in the order they were added.
   * O(1) complexity.
   * @return a List of food items
   */
  def getItems: List[T] = items.toList

  /**
   * Calculates the total calories of all food items in the log.
   * O(n) complexity.
   * @return the sum of calories
   */
  def totalCalories: Int = items.map(_.caloriesProperty()).sum

  /**
   * Returns a new list of items sorted by calories.
   * O(n log n) complexity.
   * @param descending if true, sorts in descending order
   * @return a List of items sorted by calories
   */
  def sortByCalories(descending: Boolean = false): List[T] = {
    val sorted = items.sortBy(_.caloriesProperty().toInt)
    if (descending) sorted.reverse.toList else sorted.toList
  }

  /**
   * Groups items by their food category.
   * O(n) complexity.
   * @return a Map from FoodCategory to List of items
   */
  def groupByCategory(): Map[FoodCategory, List[T]] =
    items.groupBy(_.category).view.mapValues(_.toList).toMap

  /**
   * Returns all items of a given category.
   * O(n) complexity.
   * @param cat the category to filter by
   * @return a List of items in the given category
   */
  def getItemsByCategory(cat: FoodCategory): List[T] =
    items.filter(_.category == cat).toList

  /**
   * Exports the meal log as a JSON string.
   * O(n) complexity.
   * @return JSON string representation of the log
   */
  override def toJson(): String = {
    implicit val foodItemWrites: Writes[T] = new Writes[T] {
      def writes(item: T): JsValue = Json.obj(
        "name" -> item.nameProperty.value,
        "calories" -> item.caloriesProperty.value,
        "category" -> item.categoryProperty.value,
        "dateTime" -> item.dateTimeProperty.value
      )
    }
    Json.prettyPrint(Json.toJson(items.toList))
  }

  /**
   * Returns an iterator over the items in the log.
   * O(1) complexity.
   * @return iterator of items
   */
  override def iterator: Iterator[T] = items.iterator

  /**
   * Returns a summary string for the meal log.
   * @return summary like "MealLog: 5 items, 1100 kcal total"
   */
  override def toString: String = s"MealLog: ${items.size} items, ${totalCalories} kcal total"
}
