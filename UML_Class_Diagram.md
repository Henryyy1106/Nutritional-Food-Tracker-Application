#UML Class Diagram - Nutritional Food Tracker

## PlantUML Code

```plantuml
@startuml NutritionalFoodTracker

' Styling
skinparam classAttributeIconSize 0
skinparam classFontSize 10
skinparam classFontName Arial
skinparam backgroundColor white

' Abstract Classes and Interfaces
abstract class FoodItem {
  + name: String
  + calories: Int
  + category: FoodCategory
  + dateTime: LocalDateTime
  + nameProperty: StringProperty
  + caloriesProperty: IntegerProperty
  + categoryProperty: StringProperty
  + dateTimeProperty: StringProperty
  --
  + description: String
  + toString(): String
}

interface FoodCategory {
  + toString(): String
}

interface Exportable {
  + toJson(): String
}

interface Iterable {
  + iterator(): Iterator
}

interface UndoAction

' Concrete Classes
class Fruit {
  --
  + isLowCalorie(threshold: Int): Boolean
  + description: String
  + toString(): String
}

class Vegetable {
  --
  + isLowCalorie(threshold: Int): Boolean
  + description: String
  + toString(): String
}

' Anonymous FoodItem Implementations
class ProteinFoodItem {
  --
  + description: String
}

class GrainFoodItem {
  --
  + description: String
}

class DairyFoodItem {
  --
  + description: String
}

class MealLog {
  - items: Vector[FoodItem]
  --
  + addItem(item: FoodItem): Unit
  + removeItem(item: FoodItem): Unit
  + clearLog(): Unit
  + getItems: List[FoodItem]
  + totalCalories: Int
  + sortByCalories(descending: Boolean): List[FoodItem]
  + groupByCategory(): Map[FoodCategory, List[FoodItem]]
  + getItemsByCategory(cat: FoodCategory): List[FoodItem]
  + toJson(): String
  + iterator: Iterator[FoodItem]
  + toString(): String
}

class MainApp {
  - mealLog: MealLog
  - foodBuffer: ObservableBuffer[FoodItem]
  - calorieLabelText: StringProperty
  - undoStack: Stack[UndoAction]
  --
  + start(): Unit
}

' Undo Action Classes
class AddAction {
  + item: FoodItem
}

class RemoveAction {
  + item: FoodItem
  + index: Int
}

class EditAction {
  + item: FoodItem
  + oldName: String
  + oldCalories: Int
}

' Category Classes
class FruitCategory
class VegetableCategory
class ProteinCategory
class GrainCategory
class DairyCategory

' Companion Objects
class FoodItemCompanion {
  + DateTimePattern: String
  + DateTimeFormatterInstance: DateTimeFormatter
  --
  + apply(name: String, calories: Int, category: FoodCategory, dateTime: LocalDateTime): FoodItem
  + unapply(item: FoodItem): Option[(String, Int, FoodCategory, LocalDateTime)]
}

class FoodCategoryCompanion {
  + allCategories: List[FoodCategory]
}

' UI Components
class ObservableBuffer {
  + add(item: FoodItem): Unit
  + remove(item: FoodItem): Unit
  + clear(): Unit
}

class FilteredBuffer {
  + predicate: FoodItem => Boolean
  + updateFilter(): Unit
}

class TableView {
  + columns: List[TableColumn]
  + selectionModel: TableViewSelectionModel
  + editable: Boolean
}

' File I/O Components
class FileChooser {
  + showSaveDialog(): File
  + showOpenDialog(): File
}

class PrintWriter {
  + write(content: String): Unit
  + close(): Unit
}

class Source {
  + fromFile(file: File): Source
  + getLines(): Iterator[String]
}

' Chart Components
class PieChart {
  + data: ObservableBuffer[PieChart.Data]
  + title: String
}

class BarChart {
  + data: ObservableBuffer[XYChart.Series]
  + title: String
}

' Relationships
FoodItem <|-- Fruit
FoodItem <|-- Vegetable
FoodItem <|-- ProteinFoodItem
FoodItem <|-- GrainFoodItem
FoodItem <|-- DairyFoodItem

FoodCategory <|-- FruitCategory
FoodCategory <|-- VegetableCategory
FoodCategory <|-- ProteinCategory
FoodCategory <|-- GrainCategory
FoodCategory <|-- DairyCategory

MealLog ..|> Exportable
MealLog ..|> Iterable
MealLog o-- FoodItem : contains

UndoAction <|-- AddAction
UndoAction <|-- RemoveAction
UndoAction <|-- EditAction

MainApp --> MealLog : uses
MainApp --> FoodItem : manages
MainApp --> UndoAction : tracks
MainApp --> ObservableBuffer : uses
MainApp --> FilteredBuffer : uses
MainApp --> TableView : uses
MainApp --> FileChooser : uses
MainApp --> PrintWriter : uses
MainApp --> Source : uses
MainApp --> PieChart : creates
MainApp --> BarChart : creates

FoodItem --> FoodCategory : has
Fruit --> FruitCategory : is
Vegetable --> VegetableCategory : is
ProteinFoodItem --> ProteinCategory : is
GrainFoodItem --> GrainCategory : is
DairyFoodItem --> DairyCategory : is

FoodItem ..> FoodItemCompanion : companion
FoodCategory ..> FoodCategoryCompanion : companion

ObservableBuffer --> FoodItem : contains
FilteredBuffer --> ObservableBuffer : filters
TableView --> FilteredBuffer : displays

@enduml
```
