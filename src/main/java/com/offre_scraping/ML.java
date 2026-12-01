package com.offre_scraping;

import java.io.File;
import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Scanner;

import weka.classifiers.Classifier;
import weka.classifiers.bayes.NaiveBayes;
import weka.classifiers.meta.FilteredClassifier;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;
import weka.core.SerializationHelper;
import weka.core.converters.ArffLoader;
import weka.filters.unsupervised.attribute.StringToWordVector;

public class ML {

    private static Instances data;
    private static FilteredClassifier model;

    public ML(String arffFilePath, boolean promptSave, boolean promptTrain) {
        ArffLoader loader = new ArffLoader();
        try {
            loader.setFile(new File(arffFilePath));
            data = loader.getDataSet();
        } catch (IOException e) {
            System.err.println("Couldn't load the arff file : " + e.getMessage());
            return;
        }

        data.setClassIndex(data.attribute("Categorie").index());

        if (promptTrain && prompt("Do you want to train the model?")) {

            StringToWordVector filter = new StringToWordVector();
            model = new FilteredClassifier();
            model.setFilter(filter);
            model.setClassifier(new NaiveBayes());
            try {
                model.buildClassifier(data);

            } catch (Exception e) {
                System.err.println("Couldn't build the model's classifier : " + e.getMessage());
            }
        }
        if (promptSave && prompt("Do you want to save this model?")) {
            saveModel(model, "job_data_model.bin");
        }

    }

    public static void saveModel(Classifier model, String Name) {
        try {
            SerializationHelper.write(Name, model);
            System.out.println("Model was saved successfully as '" + Name + "'");
        } catch (Exception e) {
            System.out.println("Couldn't save the model : " + e.getMessage());
        }
    }

    public static Object readModel(String path) {
        try {
            model = (FilteredClassifier) SerializationHelper.read(path);
        } catch (Exception e) {
            System.out.println("Couldn't load the model : " + e.getMessage());
        } finally {
            System.out.println("Loaded the model successfully");
        }
        return model;
    }

    public static void testModel(Job j) {

        Instance testData = new DenseInstance(data.numAttributes());
        testData.setDataset(data);
        testData.setValue(data.attribute("Description"), j.getDescription());
        testData.setValue(data.attribute("Niveau_education"), j.getNiveauEtude());
        testData.setValue(data.attribute("Emplacement"), j.getEmplacement());
        testData.setValue(data.attribute("Type_contrat"), j.getTypeContrat());
        testData.setMissing(data.attribute("Categorie"));

        try {
            double predictor = model.classifyInstance(testData);
            String prediction = data.classAttribute().value((int) predictor);
            System.out.println("The predicted category is : " + prediction);
        } catch (Exception e) {
            System.out.println("Couldn't predict : " + e.getMessage());
        }

    }

    public static void testModel(String desc, String niv_etu, String localisation, String contrat) {

        Instance testData = new DenseInstance(data.numAttributes());
        testData.setDataset(data);
        testData.setValue(data.attribute("Description"), desc.toLowerCase().trim());
        testData.setValue(data.attribute("Niveau_education"), niv_etu.toLowerCase().trim());
        testData.setValue(data.attribute("Emplacement"), localisation.toLowerCase().trim());
        testData.setValue(data.attribute("Type_contrat"), contrat.toLowerCase().trim());
        testData.setMissing(data.attribute("Categorie"));

        try {
            double[] predictionDistribution = model.distributionForInstance(testData);
            int total_categories = data.classAttribute().numValues();
            int maxWidthCategorie = 0;
            for (int i = 0; i < total_categories; i++) {

                maxWidthCategorie = (data.classAttribute().value(i).length() > maxWidthCategorie)
                        ? data.classAttribute().value(i).length()
                        : maxWidthCategorie;
            }
            System.out.println("\n\u001b[1m\u001b[38;2;255;120;120mYour results!\u001b[0m");
            for (int k = 0; k < predictionDistribution.length; k++) {
                String color = "";
                String categorie = data.classAttribute().value(k);
                int space = maxWidthCategorie - categorie.length() - String.format("%d", k).length() + 3;
                String colon = ":";
                if (space >= 0) {
                    colon = " ".repeat(space) + " :";
                }
                if (predictionDistribution[k] > 0.4F) {
                    color = "\u001b[38;2;120;255;120m";
                }
                System.out.printf("%s\u001b[1m%d - %s\u001b[0m%s\u001b[38;2;120;120;255m %f \u001b[0m\n", color, k,
                        categorie, colon, predictionDistribution[k]);
            }

        } catch (Exception e) {
            System.out.println("Couldn't predict : " + e.getMessage());
        }

    }

    public static boolean prompt(String text) {
        System.out.printf("\u001b[1m%s[Y/N]\u001b[0m\n", text);
        Scanner prompt = new Scanner(System.in);
        try{
            if(prompt.hasNextLine()){
                String answer = prompt.nextLine();
                return answer.matches("[yY]");
            }
        } catch (IllegalStateException | NoSuchElementException e ) {
            System.out.println("Couldn't prompt : " + e.getMessage());
        }
        prompt.close();
        return false;

    }
}