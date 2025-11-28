import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.control._
import scalafx.scene.layout.{VBox, HBox, Priority}
import scalafx.collections.ObservableBuffer
import scalafx.beans.property.StringProperty
import scalafx.geometry.Insets
import model._
import java.time.LocalDateTime
import scalafx.stage.FileChooser
import java.io.{File, PrintWriter}
import scala.io.Source
import java.time.format.DateTimeFormatter
import play.api.libs.json._
import scalafx.scene.text.{Font, FontWeight}
import scalafx.scene.paint.Color
import scalafx.scene.layout.BorderStrokeStyle
import scalafx.scene.layout.BorderWidths
import scalafx.scene.layout.CornerRadii
import scalafx.scene.layout.Border
import scalafx.scene.layout.BorderStroke
import scalafx.collections.transformation.FilteredBuffer
import scala.collection.mutable.Stack
import scalafx.scene.control.TableRow
import scalafx.scene.control.DatePicker
import java.time.LocalDate
import scalafx.scene.chart.{PieChart, BarChart, CategoryAxis, NumberAxis, XYChart}
import scalafx.stage.Stage
import scalafx.embed.swing.SwingFXUtils
import javax.imageio.ImageIO
import scalafx.scene.image.WritableImage
import scalafx.scene.control.cell.TextFieldTableCell
import scalafx.Includes._
import scalafx.application.Platform
import scalafx.scene.control.Alert
import scalafx.scene.control.Alert.AlertType
import scalafx.scene.SnapshotParameters

object MainApp extends JFXApp3 {

  var mealLog = new MealLog[FoodItem]()
  val foodBuffer = ObservableBuffer[FoodItem]()
  val calorieLabelText = StringProperty(s"Total Calories: ${mealLog.totalCalories}")

  override def start(): Unit = {
    val nameField = new TextField { promptText = "Enter food name" }
    val caloriesField = new TextField { promptText = "Enter calories" }
    val typeChoice = new ChoiceBox[String](ObservableBuffer("Fruit", "Vegetable", "Protein", "Grain", "Dairy")) {
      value = "Fruit"
    }

    val feedbackLabel = new Label {
      style = "-fx-text-fill: red;"
      visible = false
    }

    sealed trait UndoAction
    case class AddAction(item: FoodItem) extends UndoAction
    case class RemoveAction(item: FoodItem, index: Int) extends UndoAction
    case class EditAction(item: FoodItem, oldName: String, oldCalories: Int) extends UndoAction
    val undoStack = Stack.empty[UndoAction]

    val undoButton: Button = new Button("Undo") {
      disable = true
      onAction = _ => {
        if (undoStack.nonEmpty) {
          undoStack.pop() match {
            case AddAction(item) =>
              foodBuffer -= item
              // Remove item from mealLog by rebuilding
              val items = mealLog.getItems.filterNot(_ eq item)
              val newLog = new MealLog[FoodItem]()
              items.foreach(newLog.addItem)
              mealLog = newLog
              calorieLabelText.value = s"Total Calories: ${mealLog.totalCalories}"
              feedbackLabel.text = s"Undo: Removed ${item.description}"
              feedbackLabel.style = "-fx-text-fill: orange;"
              feedbackLabel.visible = true
            case RemoveAction(item, idx) =>
              foodBuffer.insert(idx, item)
              mealLog.addItem(item)
              calorieLabelText.value = s"Total Calories: ${mealLog.totalCalories}"
              feedbackLabel.text = s"Undo: Restored ${item.description}"
              feedbackLabel.style = "-fx-text-fill: orange;"
              feedbackLabel.visible = true
            case EditAction(item, oldName, oldCalories) =>
              item.nameProperty.value = oldName
              item.caloriesProperty.value = oldCalories
              calorieLabelText.value = s"Total Calories: ${mealLog.totalCalories}"
              feedbackLabel.text = s"Undo: Reverted edit on ${item.description}"
              feedbackLabel.style = "-fx-text-fill: orange;"
              feedbackLabel.visible = true
          }
        }
      }
    }

    val addButton = new Button("Add Food") {
      onAction = _ => {
        val name = nameField.text.value.trim
        val caloriesOpt = caloriesField.text.value.toIntOption
        val calories = caloriesOpt.getOrElse(0)
        if (name.isEmpty || calories <= 0) {
          feedbackLabel.text = "Please enter a valid name and positive calories."
          feedbackLabel.visible = true
        } else {
          val now = LocalDateTime.now()
          val item: FoodItem = typeChoice.value.value match {
            case "Fruit" => new Fruit(name, calories, now)
            case "Vegetable" => new Vegetable(name, calories, now)
            case "Protein" => new FoodItem(name, calories, ProteinCategory, now) {
              override def description: String = s"Protein: $nameProperty (${caloriesProperty()} kcal)"
            }
            case "Grain" => new FoodItem(name, calories, GrainCategory, now) {
              override def description: String = s"Grain: $nameProperty (${caloriesProperty()} kcal)"
            }
            case "Dairy" => new FoodItem(name, calories, DairyCategory, now) {
              override def description: String = s"Dairy: $nameProperty (${caloriesProperty()} kcal)"
            }
          }
        mealLog.addItem(item)
        foodBuffer += item
          undoStack.push(AddAction(item))
          undoButton.disable = false
          calorieLabelText.value = s"Total Calories: ${mealLog.totalCalories}"
          feedbackLabel.text = s"Added: ${item.description}"
          feedbackLabel.style = "-fx-text-fill: green;"
          feedbackLabel.visible = true
        nameField.clear()
        caloriesField.clear()
      }
    }
    }

    val searchField = new TextField {
      promptText = "Search by name or category..."
      minWidth = 200
    }
    val filteredBuffer = new FilteredBuffer(foodBuffer)

    val tableView = new TableView[FoodItem](filteredBuffer) {
      editable = true
      columns ++= List(
        new TableColumn[FoodItem, String] {
          text = "Name"
          cellValueFactory = _.value.nameProperty
          cellFactory = TextFieldTableCell.forTableColumn[FoodItem]()
          onEditCommit = (evt) => {
            val oldName = evt.rowValue.nameProperty.value
            val oldCalories = evt.rowValue.caloriesProperty.value
            undoStack.push(EditAction(evt.rowValue, oldName, oldCalories))
            undoButton.disable = false
            evt.rowValue.nameProperty.value = evt.newValue
            calorieLabelText.value = s"Total Calories: ${mealLog.totalCalories}"
            feedbackLabel.text = s"Edited: ${evt.rowValue.description}"
            feedbackLabel.style = "-fx-text-fill: blue;"
            feedbackLabel.visible = true
          }
          hgrow = Priority.Always
        },
        new TableColumn[FoodItem, Int]("Calories") {
          cellValueFactory = _.value.caloriesProperty.asInstanceOf[scalafx.beans.value.ObservableValue[Int, Int]]
          cellFactory = TextFieldTableCell.forTableColumn[FoodItem, Int](new scalafx.util.StringConverter[Int] {
            def toString(i: Int): String = i.toString
            def fromString(s: String): Int = s.toIntOption.getOrElse(0)
          })
          onEditCommit = (evt) => {
            val oldName = evt.rowValue.nameProperty.value
            val oldCalories = evt.rowValue.caloriesProperty.value
            undoStack.push(EditAction(evt.rowValue, oldName, oldCalories))
            undoButton.disable = false
            evt.rowValue.caloriesProperty.value = evt.newValue
            calorieLabelText.value = s"Total Calories: ${mealLog.totalCalories}"
            feedbackLabel.text = s"Edited: ${evt.rowValue.description}"
            feedbackLabel.style = "-fx-text-fill: blue;"
            feedbackLabel.visible = true
          }
          hgrow = Priority.Always
        },
        new TableColumn[FoodItem, String]("Category") {
          cellValueFactory = _.value.categoryProperty
          hgrow = Priority.Always
        },
        new TableColumn[FoodItem, String]("Date/Time") {
          cellValueFactory = _.value.dateTimeProperty
          hgrow = Priority.Always
        }
      )
      columnResizePolicy = TableView.ConstrainedResizePolicy
      prefHeight = 250
    }
    tableView.items = filteredBuffer

    val removeButton = new Button("Remove Selected") {
      disable <== tableView.selectionModel().selectedItemProperty().isNull
      onAction = _ => {
        val selected = tableView.selectionModel().getSelectedItem
        if (selected != null) {
          val idx = foodBuffer.indexOf(selected)
          foodBuffer -= selected
          // Remove from mealLog as well
          val items = mealLog.getItems.filterNot(_ eq selected)
          val newLog = new MealLog[FoodItem]()
          items.foreach(newLog.addItem)
          mealLog = newLog // update internal state
          undoStack.push(RemoveAction(selected, idx))
          undoButton.disable = false
          calorieLabelText.value = s"Total Calories: ${mealLog.totalCalories}"
          feedbackLabel.text = s"Removed: ${selected.description}"
          feedbackLabel.style = "-fx-text-fill: orange;"
          feedbackLabel.visible = true
        }
      }
    }

    val saveButton = new Button("Save Log (CSV)") {
      onAction = _ => {
        val chooser = new FileChooser { title = "Save Meal Log as CSV" }
        chooser.extensionFilters.add(new FileChooser.ExtensionFilter("CSV File", "*.csv"))
        val file = chooser.showSaveDialog(stage)
        if (file != null) {
          val writer = new PrintWriter(file)
          writer.println("Name,Calories,Category,DateTime")
          foodBuffer.foreach { item =>
            writer.println(s"${item.nameProperty.value},${item.caloriesProperty.value},${item.categoryProperty.value},${item.dateTimeProperty.value}")
          }
          writer.close()
          feedbackLabel.text = s"Saved log to ${file.getName}"
          feedbackLabel.style = "-fx-text-fill: green;"
          feedbackLabel.visible = true
        }
      }
    }

    val loadButton = new Button("Load Log (CSV)") {
      onAction = _ => {
        val chooser = new FileChooser { title = "Load Meal Log from CSV" }
        chooser.extensionFilters.add(new FileChooser.ExtensionFilter("CSV File", "*.csv"))
        val file = chooser.showOpenDialog(stage)
        if (file != null) {
          val lines = Source.fromFile(file).getLines().drop(1) // skip header
          foodBuffer.clear()
          mealLog = new MealLog[FoodItem]()
          lines.foreach { line =>
            val Array(name, cal, cat, dt) = line.split(",").map(_.trim)
            val category = cat match {
              case "Fruit" => FruitCategory
              case "Vegetable" => VegetableCategory
              case "Protein" => ProteinCategory
              case "Grain" => GrainCategory
              case "Dairy" => DairyCategory
              case _ => FruitCategory
            }
            val dateTime = java.time.LocalDateTime.parse(dt, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
            val item: FoodItem = category match {
              case FruitCategory => new Fruit(name, cal.toInt, dateTime)
              case VegetableCategory => new Vegetable(name, cal.toInt, dateTime)
              case _ => new FoodItem(name, cal.toInt, category, dateTime) {
                override def description: String = s"${cat}: $nameProperty (${cal.toInt} kcal)"
              }
            }
            mealLog.addItem(item)
            foodBuffer += item
          }
          calorieLabelText.value = s"Total Calories: ${mealLog.totalCalories}"
          feedbackLabel.text = s"Loaded log from ${file.getName}"
          feedbackLabel.style = "-fx-text-fill: green;"
          feedbackLabel.visible = true
        }
      }
    }

    // JSON format for FoodItem
    implicit val foodItemWrites: Writes[FoodItem] = new Writes[FoodItem] {
      def writes(item: FoodItem): JsValue = Json.obj(
        "name" -> item.nameProperty.value,
        "calories" -> item.caloriesProperty.value,
        "category" -> item.categoryProperty.value,
        "dateTime" -> item.dateTimeProperty.value
      )
    }
    implicit val foodItemReads: Reads[FoodItem] = new Reads[FoodItem] {
      def reads(json: JsValue): JsResult[FoodItem] = for {
        name <- (json \ "name").asOpt[String].map(JsSuccess(_)).getOrElse(JsError("Missing name"))
        cal  <- (json \ "calories").asOpt[Int].map(JsSuccess(_)).getOrElse(JsError("Missing calories"))
        cat  <- (json \ "category").asOpt[String].map(JsSuccess(_)).getOrElse(JsError("Missing category"))
        dt   <- (json \ "dateTime").asOpt[String].map(JsSuccess(_)).getOrElse(JsError("Missing dateTime"))
      } yield {
        val category = cat match {
          case "Fruit" => FruitCategory
          case "Vegetable" => VegetableCategory
          case "Protein" => ProteinCategory
          case "Grain" => GrainCategory
          case "Dairy" => DairyCategory
          case _ => FruitCategory
        }
        val dateTime = java.time.LocalDateTime.parse(dt, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        category match {
          case FruitCategory => new Fruit(name, cal, dateTime)
          case VegetableCategory => new Vegetable(name, cal, dateTime)
          case _ => new FoodItem(name, cal, category, dateTime) {
            override def description: String = s"${cat}: $nameProperty (${cal} kcal)"
          }
        }
      }
    }

    val saveJsonButton = new Button("Save Log (JSON)") {
      onAction = _ => {
        import play.api.libs.json._
        implicit val foodItemWrites: Writes[FoodItem] = new Writes[FoodItem] {
          def writes(item: FoodItem): JsValue = Json.obj(
            "name" -> item.nameProperty.value,
            "calories" -> item.caloriesProperty.value,
            "category" -> item.categoryProperty.value,
            "dateTime" -> item.dateTimeProperty.value
          )
        }
        val chooser = new FileChooser { title = "Save Meal Log as JSON" }
        chooser.extensionFilters.add(new FileChooser.ExtensionFilter("JSON File", "*.json"))
        val file = chooser.showSaveDialog(stage)
        if (file != null) {
          val json = Json.prettyPrint(Json.toJson(foodBuffer.toList))
          val writer = new PrintWriter(file)
          writer.write(json)
          writer.close()
          feedbackLabel.text = s"Saved log to ${file.getName} (JSON)"
          feedbackLabel.style = "-fx-text-fill: green;"
          feedbackLabel.visible = true
        }
      }
    }

    val loadJsonButton = new Button("Load Log (JSON)") {
      onAction = _ => {
        import play.api.libs.json._
        implicit val foodItemReads: Reads[FoodItem] = new Reads[FoodItem] {
          def reads(json: JsValue): JsResult[FoodItem] = for {
            name <- (json \ "name").asOpt[String].map(JsSuccess(_)).getOrElse(JsError("Missing name"))
            cal <- (json \ "calories").asOpt[Int].map(JsSuccess(_)).getOrElse(JsError("Missing calories"))
            cat <- (json \ "category").asOpt[String].map(JsSuccess(_)).getOrElse(JsError("Missing category"))
            dt <- (json \ "dateTime").asOpt[String].map(JsSuccess(_)).getOrElse(JsError("Missing dateTime"))
          } yield {
            val category = cat match {
              case "Fruit" => FruitCategory
              case "Vegetable" => VegetableCategory
              case "Protein" => ProteinCategory
              case "Grain" => GrainCategory
              case "Dairy" => DairyCategory
              case _ => FruitCategory
            }
            val dateTime = java.time.LocalDateTime.parse(dt, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
            category match {
              case FruitCategory => new Fruit(name, cal, dateTime)
              case VegetableCategory => new Vegetable(name, cal, dateTime)
              case _ => new FoodItem(name, cal, category, dateTime) {
                override def description: String = s"${cat}: $nameProperty (${cal} kcal)"
              }
            }
          }
        }
        val chooser = new FileChooser { title = "Load Meal Log from JSON" }
        chooser.extensionFilters.add(new FileChooser.ExtensionFilter("JSON File", "*.json"))
        val file = chooser.showOpenDialog(stage)
        if (file != null) {
          val source = Source.fromFile(file)
          val jsonStr = try source.mkString finally source.close()
          val json = Json.parse(jsonStr)
          val items = json.as[List[FoodItem]]
          foodBuffer.clear()
          mealLog = new MealLog[FoodItem]()
          items.foreach { item =>
            mealLog.addItem(item)
            foodBuffer += item
          }
          calorieLabelText.value = s"Total Calories: ${mealLog.totalCalories}"
          feedbackLabel.text = s"Loaded log from ${file.getName} (JSON)"
          feedbackLabel.style = "-fx-text-fill: green;"
          feedbackLabel.visible = true
        }
      }
    }

    val showChartsButton = new Button("Show Charts") {
      onAction = _ => {
        // PieChart: Calories by Category
        val catTotals = foodBuffer.groupBy(_.categoryProperty.value).view.mapValues(_.map(_.caloriesProperty.value).sum[Int]).toMap[String,Int]
        val pieData = catTotals.map { case (cat, total) => PieChart.Data(cat, total) }.toSeq
        val pieChart = new PieChart(scalafx.collections.ObservableBuffer(pieData: _*)) {
          title = "Calories by Category"
          labelsVisible = true
        }
        // BarChart: Daily Calorie Intake
        val dayTotals = foodBuffer.groupBy(_.dateTimeProperty.value.take(10)).view.mapValues(_.map(_.caloriesProperty.value).sum[Int]).toMap[String,Int]
        val barChart = new BarChart(CategoryAxis("Date"), NumberAxis("Calories")) {
          title = "Daily Calorie Intake"
          data = scalafx.collections.ObservableBuffer(
            dayTotals.toSeq.sorted.map { case (date, total) =>
              val series = new XYChart.Series[String, Number] {
                name = date
                data() += XYChart.Data(date, total)
              }
              series.delegate
            }: _*
          )
          categoryGap = 10
          barGap = 2
        }
        // Chart export button
        val exportButton = new Button("Export Chart as PNG")
        var chartToExport: scalafx.scene.Node = pieChart
        exportButton.onAction = _ => {
          val chooser = new FileChooser { title = "Export Chart as PNG" }
          chooser.extensionFilters.add(new FileChooser.ExtensionFilter("PNG Image", "*.png"))
          val file = chooser.showSaveDialog(stage)
          if (file != null) {
            Platform.runLater {
              chartToExport.applyCss()
              val width = chartToExport.boundsInParent.value.width.toInt.max(1)
              val height = chartToExport.boundsInParent.value.height.toInt.max(1)
              if (width > 1 && height > 1) {
                val img = new WritableImage(width, height)
                chartToExport.snapshot(new SnapshotParameters, img)
                try {
                  ImageIO.write(SwingFXUtils.fromFXImage(img, null), "png", file)
                } catch {
                  case ex: Exception =>
                    new Alert(AlertType.Error) {
                      title = "Export Error"
                      headerText = "Failed to export chart"
                      contentText = ex.getMessage
                    }.showAndWait()
                }
              } else {
                new Alert(AlertType.Error) {
                  title = "Export Error"
                  headerText = "Chart not visible"
                  contentText = "The chart must be visible before exporting. Try resizing the window or switching tabs."
                }.showAndWait()
              }
            }
          }
        }
        // Dialog with tabs for charts
        val tabPane = new scalafx.scene.control.TabPane {
          tabs = Seq(
            new scalafx.scene.control.Tab {
              text = "Pie Chart"
              content = pieChart
              onSelectionChanged = _ => chartToExport = pieChart
            },
            new scalafx.scene.control.Tab {
              text = "Bar Chart"
              content = barChart
              onSelectionChanged = _ => chartToExport = barChart
            }
          )
        }
        val chartStage = new Stage {
          title = "Charts"
          scene = new Scene(600, 400) {
            root = new VBox(10) {
              padding = Insets(10)
              children = Seq(tabPane, exportButton)
            }
          }
        }
        chartStage.show()
      }
    }

    val categoryFilter = new ChoiceBox[String](ObservableBuffer("All", "Fruit", "Vegetable", "Protein", "Grain", "Dairy")) {
      value = "All"
      minWidth = 100
    }
    val minCalField = new TextField { promptText = "Min cal"; minWidth = 60 }
    val maxCalField = new TextField { promptText = "Max cal"; minWidth = 60 }
    val fromDatePicker = new DatePicker { promptText = "From"; minWidth = 110 }
    val toDatePicker = new DatePicker { promptText = "To"; minWidth = 110 }

    def filterPredicate(item: FoodItem): Boolean = {
      val query = searchField.text.value.toLowerCase.trim
      val catOk = categoryFilter.value.value == "All" || item.categoryProperty.value == categoryFilter.value.value
      val minCal = minCalField.text.value.toIntOption.getOrElse(Int.MinValue)
      val maxCal = maxCalField.text.value.toIntOption.getOrElse(Int.MaxValue)
      val calOk = item.caloriesProperty.value >= minCal && item.caloriesProperty.value <= maxCal
      val fromDate = Option(fromDatePicker.value.value).getOrElse(LocalDate.MIN)
      val toDate = Option(toDatePicker.value.value).getOrElse(LocalDate.MAX)
      val itemDate = LocalDate.parse(item.dateTimeProperty.value.take(10))
      val dateOk = !itemDate.isBefore(fromDate) && !itemDate.isAfter(toDate)
      val searchOk = query.isEmpty || item.nameProperty.value.toLowerCase.contains(query) || item.categoryProperty.value.toLowerCase.contains(query)
      catOk && calOk && dateOk && searchOk
    }

    def updateFilter(): Unit = {
      filteredBuffer.predicate = filterPredicate
    }

    // Attach listeners
    searchField.text.onChange { (_, _, _) => updateFilter() }
    categoryFilter.value.onChange { (_, _, _) => updateFilter() }
    minCalField.text.onChange { (_, _, _) => updateFilter() }
    maxCalField.text.onChange { (_, _, _) => updateFilter() }
    fromDatePicker.value.onChange { (_, _, _) => updateFilter() }
    toDatePicker.value.onChange { (_, _, _) => updateFilter() }

    val calorieLabel = new Label {
      text <== calorieLabelText
      style = "-fx-font-size: 16px; -fx-font-weight: bold;"
    }

    val summaryLabel = new Label {
      text = "Summary: Total Items: 0, Average Calories: 0.0"
      font = Font.font("Arial", FontWeight.Bold, 14)
      textFill = Color.DarkSlateBlue
      border = new Border(new BorderStroke(Color.LightGray, BorderStrokeStyle.Solid, CornerRadii(5), BorderWidths(1)))
      padding = Insets(8)
      style = "-fx-background-color: #f4f4f4;"
    }

    def updateSummary(): Unit = {
      val total = foodBuffer.size
      val avg = if (total > 0) foodBuffer.map(_.caloriesProperty.value).sum[Int].toDouble / total else 0.0
      summaryLabel.text = f"Summary: Total Items: $total, Average Calories: $avg%.1f"
    }

    // Update summary whenever foodBuffer changes
    foodBuffer.onChange { (_, _) => updateSummary() }
    // Also update after load/add/remove

    val tableHeader = new Label("Meal Log") {
      font = Font.font("Arial", FontWeight.Bold, 16)
      textFill = Color.DarkSlateGray
      padding = Insets(0, 0, 5, 0)
    }
    val inputHeader = new Label("Add Food Item") {
      font = Font.font("Arial", FontWeight.Bold, 14)
      textFill = Color.DarkSlateGray
      padding = Insets(0, 0, 5, 0)
    }

    val categoryColors = Map(
      "Fruit" -> "#FFFACD",        // LemonChiffon
      "Vegetable" -> "#E0FFE0",    // Light green
      "Protein" -> "#E0E0FF",      // Light blue
      "Grain" -> "#FFF5E0",        // Wheat
      "Dairy" -> "#F0F8FF"         // AliceBlue
    )
    tableView.rowFactory = { _ =>
      val row = new TableRow[FoodItem]()
      row.item.onChange { (_, _, food) =>
        if (food != null) {
          val base = categoryColors.getOrElse(food.categoryProperty.value, "#FFFFFF")
          val highCal = food.caloriesProperty.value > 500
          row.style =
            if (highCal) s"-fx-background-color: $base, #FFCCCC;" // Red tint for high-calorie
            else s"-fx-background-color: $base;"
        } else {
          row.style = ""
        }
      }
      row
    }

    val allCategories: List[FoodCategory] = List(FruitCategory, VegetableCategory, ProteinCategory, GrainCategory, DairyCategory)

    stage = new JFXApp3.PrimaryStage {
      title = "Nutritional Food Tracker"
      scene = new Scene(420, 420) {
        root = new VBox(15) {
          padding = Insets(15)
          children = Seq(
            inputHeader,
            new HBox(10) {
              children = Seq(nameField, caloriesField, typeChoice, addButton, removeButton, undoButton, saveButton, loadButton, saveJsonButton, loadJsonButton, showChartsButton)
            },
            feedbackLabel,
            new HBox(10) {
              children = Seq(
                new Label("Search:"), searchField,
                new Label("Category:"), categoryFilter,
                new Label("Calories:"), minCalField, new Label("-"), maxCalField,
                new Label("Date:"), fromDatePicker, new Label("-"), toDatePicker
              )
              padding = Insets(0, 0, 5, 0)
            },
            tableHeader,
            tableView,
            summaryLabel,
            calorieLabel
          )
        }
      }
    }
  }
}
