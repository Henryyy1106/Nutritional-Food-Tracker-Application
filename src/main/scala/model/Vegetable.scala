package model

import java.time.LocalDateTime

/**
 * Represents a vegetable food item.
 *
 * @param name the name of the vegetable
 * @param calories the number of calories (must be >= 0)
 * @param dateTime the date and time the item was added (default: now)
 *
 * @example val carrot = new Vegetable("Carrot", 41)
 */
final class Vegetable(name: String, calories: Int, dateTime: LocalDateTime = LocalDateTime.now())
  extends FoodItem(name, calories, VegetableCategory, dateTime) {
  require(calories >= 0, "Calories must be non-negative.")

  /**
   * Returns a formatted description of the vegetable.
   * @return a string like "Vegetable: Carrot (41 kcal)"
   */
  override def description: String = s"Vegetable: ${nameProperty.value} (${caloriesProperty.value} kcal)"

  /**
   * Returns a string representation for debugging.
   */
  override def toString: String = description
}
