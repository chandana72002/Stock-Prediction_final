package com.example.demo.weka;

import java.util.Random;

import weka.classifiers.Classifier;
import weka.classifiers.Evaluation;
import weka.classifiers.functions.Logistic;
import weka.core.Instances;
import weka.core.converters.ConverterUtils.DataSource;

public class WekaTrainer {

    public static void main(String[] args) throws Exception {

        // 1️⃣ Load dataset
        DataSource source = new DataSource(
                "src/main/resources/stock_dataset_1000.csv");
        Instances data = source.getDataSet();

        // 2️⃣ Set class attribute (Trend)
        data.setClassIndex(data.numAttributes() - 1);

        // 3️⃣ Choose algorithm
        Classifier model = new Logistic();

        // 4️⃣ Train model
        model.buildClassifier(data);

        // 5️⃣ Evaluate model (10-fold CV)
        Evaluation eval = new Evaluation(data);
        eval.crossValidateModel(model, data, 10, new Random(1));

        // 6️⃣ Print results
        System.out.println("MODEL TRAINED SUCCESSFULLY");
        System.out.println("Accuracy: " + ((1 - eval.errorRate()) * 100));
        System.out.println(eval.toSummaryString());
        System.out.println(eval.toMatrixString());
    }
}