package model

import scalafx.beans.property.{StringProperty, IntegerProperty, BooleanProperty}
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Represents a food category. Each case object overrides toString for display.
 */
sealed trait FoodCategory {
  /**
   * Returns the display name of the food category.
   * @return a user-friendly string representing the category
   */
  override def toString: String = this match {
    case FruitCategory => "Fruit"
    case VegetableCategory => "Vegetable"
    case ProteinCategory => "Protein"
    case GrainCategory => "Grain"
    case DairyCategory => "Dairy"
  }
}

/**
 * Represents the fruit food category.
 */
case object FruitCategory extends FoodCategory
/**
 * Represents the vegetable food category.
 */
case object VegetableCategory extends FoodCategory
/**
 * Represents the protein food category.
 */
case object ProteinCategory extends FoodCategory
/**
 * Represents the grain food category.
 */
case object GrainCategory extends FoodCategory
/**
 * Represents the dairy food category.
 */
case object DairyCategory extends FoodCategory

/**
 * Companion object for FoodCategory, containing all category instances.
 */
object FoodCategory {
  /** List of all defined food categories. */
  val allCategories: List[FoodCategory] =
    List(FruitCategory, VegetableCategory, ProteinCategory, GrainCategory, DairyCategory)
}

/**
 * Represents a food item with name, calories, category, and date/time.
 * Provides properties for UI binding and a description for display.
 *
 * @constructor Creates a new FoodItem. Use the companion object's apply for generic instantiation.
 * @param name the name of the food item
 * @param calories the number of calories (must be >= 0)
 * @param category the food category
 * @param dateTime the date and time the item was added (default: now)
 *
 * @note This is an abstract class. Use subclasses or the companion object for instantiation.
 */
abstract class FoodItem(
  val name: String,
  val calories: Int,
  val category: FoodCategory,
  val dateTime: LocalDateTime = LocalDateTime.now()
) {
  require(calories >= 0, "Calories must be non-negative.")

  /** Name property for UI binding. */
  val nameProperty: StringProperty = StringProperty(name)
  /** Calories property for UI binding. */
  val caloriesProperty: IntegerProperty = IntegerProperty(calories)
  /** Category property for UI binding. */
  val categoryProperty: StringProperty = StringProperty(category.toString)
  /** Date/time property for UI binding. */
  val dateTimeProperty: StringProperty = StringProperty(dateTime.format(FoodItem.DateTimeFormatterInstance))

  /**
   * Returns a human-readable description of the food item.
   * This method must be implemented by subclasses.
   *
   * @return a string describing the food item
   */
  def description: String

  /**
   * Returns the description for display in UI components.
   * @return the description string
   */
  override def toString: String = description
}

object FoodItem {
  /** Date/time formatter pattern for all food items. */
  val DateTimePattern: String = "yyyy-MM-dd HH:mm:ss"
  /** Formatter for date/time. */
  val DateTimeFormatterInstance: DateTimeFormatter = DateTimeFormatter.ofPattern(DateTimePattern)

  /**
   * Factory method to create a generic FoodItem instance.
   *
   * @param name the name of the food item
   * @param calories the number of calories (must be >= 0)
   * @param category the food category
   * @param dateTime the date and time the item was added
   * @return a new FoodItem instance
   */
  def apply(name: String, calories: Int, category: FoodCategory, dateTime: LocalDateTime): FoodItem =
    new FoodItem(name, calories, category, dateTime) {
      /**
       * Returns a generic description for the food item.
       * @return a string describing the food item
       */
      override def description: String = s"${this.category.toString}: ${this.name} (${this.calories} kcal)"
    }

  /**
   * Extractor for pattern matching on FoodItem.
   *
   * @param item the FoodItem instance
   * @return Option of (name, calories, category, dateTime)
   */
  def unapply(item: FoodItem): Option[(String, Int, FoodCategory, LocalDateTime)] =
    Some((item.name, item.calories, item.category, item.dateTime))
}
