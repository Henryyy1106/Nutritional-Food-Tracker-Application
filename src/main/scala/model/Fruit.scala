package model

import java.time.LocalDateTime

/**
 * Represents a fruit food item.
 *
 * @param name the name of the fruit
 * @param calories the number of calories (must be >= 0)
 * @param dateTime the date and time the item was added (default: now)
 *
 * @example val apple = new Fruit("Apple", 52)
 */
final class Fruit(name: String, calories: Int, dateTime: LocalDateTime = LocalDateTime.now())
  extends FoodItem(name, calories, FruitCategory, dateTime) {
  require(calories >= 0, "Calories must be non-negative.")

  /**
   * Returns a formatted description of the fruit.
   * @return a string like "Fruit: Apple (52 kcal)"
   */
  override def description: String = s"Fruit: ${nameProperty.value} (${caloriesProperty.value} kcal)"

  /**
   * Returns a string representation for debugging.
   */
  override def toString: String = description
}
