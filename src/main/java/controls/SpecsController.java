package controls;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.HashMap;

public class SpecsController {

    @FXML
    private TextField margRev, meatRev, vegRev,
            margExp, meatExp, vegExp,
            margProb, meatProb, vegProb,
            smallProb, medProb, largeProb,
            waterRev, sodaRev, beerRev,
            waterExp, sodaExp, beerExp,
            waterProb, sodaProb, beerProb,
            meanAmount, varianceAmount;
    @FXML
    private Label errorLabel;

    // method that is called when the save button is pressed
    @FXML
    public HashMap<String, Double> handleSave() {
        HashMap<String, Double> fieldValues = new HashMap<>();
        errorLabel.setText("");

        if (!getFieldValues(fieldValues)) {
            return null;
        }
        if (!validateProbabilities(fieldValues)) {
            return null;
        }
        if (!validateVariance(fieldValues)) {
            return null;
        }

        Stage stage = (Stage) errorLabel.getScene().getWindow();
        stage.close();

        return fieldValues;
    }

    // gets the values from the text fields and puts them into a hashmap
    private boolean getFieldValues(HashMap<String, Double> fieldValues) {
        final double DIVISOR = 100.0;
        try {
            // revenues and expenses
            fieldValues.put("margRev", Double.valueOf(margRev.getText()));
            fieldValues.put("margExp", Double.valueOf(margExp.getText()));
            fieldValues.put("meatRev", Double.valueOf(meatRev.getText()));
            fieldValues.put("meatExp", Double.valueOf(meatExp.getText()));
            fieldValues.put("vegRev", Double.valueOf(vegRev.getText()));
            fieldValues.put("vegExp", Double.valueOf(vegExp.getText()));
            fieldValues.put("waterRev", Double.valueOf(waterRev.getText()));
            fieldValues.put("sodaRev", Double.valueOf(sodaRev.getText()));
            fieldValues.put("beerRev", Double.valueOf(beerRev.getText()));
            fieldValues.put("waterExp", Double.valueOf(waterExp.getText()));
            fieldValues.put("sodaExp", Double.valueOf(sodaExp.getText()));
            fieldValues.put("beerExp", Double.valueOf(beerExp.getText()));

            // probabilities, divided by 100 to convert to decimal
            fieldValues.put("margProb", Double.parseDouble(margProb.getText()) / DIVISOR);
            fieldValues.put("meatProb", Double.parseDouble(meatProb.getText()) / DIVISOR);
            fieldValues.put("vegProb", Double.parseDouble(vegProb.getText()) / DIVISOR);
            fieldValues.put("smallProb", Double.parseDouble(smallProb.getText()) / DIVISOR);
            fieldValues.put("medProb", Double.parseDouble(medProb.getText()) / DIVISOR);
            fieldValues.put("largeProb", Double.parseDouble(largeProb.getText()) / DIVISOR);
            fieldValues.put("waterProb", Double.parseDouble(waterProb.getText()) / DIVISOR);
            fieldValues.put("sodaProb", Double.parseDouble(sodaProb.getText()) / DIVISOR);
            fieldValues.put("beerProb", Double.parseDouble(beerProb.getText()) / DIVISOR);

            // mean and variance
            fieldValues.put("meanAmount", Double.parseDouble(meanAmount.getText()));
            fieldValues.put("varianceAmount", Double.parseDouble(varianceAmount.getText()));
        } catch (NumberFormatException e) { // if any of the values are not numbers
            errorLabel.setText("Invalid input. Please enter a number.");
            return false;
        }
        return true;
    }

    // checks that the probabilities add up to 100%
    private boolean validateProbabilities(HashMap<String, Double> fieldValues) {
        final double TOLERANCE = 0.001; // allowed tolerance for rounding errors
        // sum of probabilities for each category
        double totalPizzaProb = fieldValues.get("margProb") + fieldValues.get("meatProb") + fieldValues.get("vegProb");
        double totalSizeProb = fieldValues.get("smallProb") + fieldValues.get("medProb") + fieldValues.get("largeProb");
        double totalDrinkProb = fieldValues.get("waterProb") + fieldValues.get("sodaProb") + fieldValues.get("beerProb");

        // check that the probabilities add up to approximately 100%
        if (Math.abs(totalPizzaProb - 1.0) > TOLERANCE ||
                Math.abs(totalSizeProb - 1.0) > TOLERANCE ||
                Math.abs(totalDrinkProb - 1.0) > TOLERANCE) {
            errorLabel.setText("Probabilities must add up to 100%.");
            return false;
        } else {
            return true;
        }
    }

    private boolean validateVariance(HashMap<String, Double> fieldValues) {
        if (fieldValues.get("varianceAmount") <= 0) {
            errorLabel.setText("Variance must be greater than 0.");
            return false;
        } else {
            return true;
        }
    }
}
