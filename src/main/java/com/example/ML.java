package com.example;

import java.io.File;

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


    public ML(String arffFilePath) {
        ArffLoader loader = new ArffLoader();
        Instances data;
        try {

            loader.setFile(new File(arffFilePath));
            data = loader.getDataSet();

            data.setClassIndex(data.attribute("Categorie").index());


            StringToWordVector filter = new StringToWordVector();
            FilteredClassifier model = new FilteredClassifier();
            model.setFilter(filter);
            model.setClassifier(new NaiveBayes());
            model.buildClassifier(data);


            Instance testData = new DenseInstance(data.numAttributes());
            testData.setDataset(data);
            testData.setValue(data.attribute("Description"),
                    "Encadrement des équipes sur chantier, suivi de l'avancement des travaux, contrôle de la qualité et de la conformité aux plans, coordination avec les sous-traitants, respect des délais et des règles de sécurité. Profil : BTS Bâtiment ou génie civil, 5 ans d'expérience en conduite de chantier, permis B.");
            testData.setValue(data.attribute("Niveau_education"), "Bac plus 2");
            testData.setValue(data.attribute("Emplacement"), "Tanger");
            testData.setValue(data.attribute("Type_contrat"), "CDI");
            testData.setMissing(data.attribute("Categorie"));

            double predictor = model.classifyInstance(testData);
            String prediction = data.classAttribute().value((int) predictor);

            System.out.println("The predicted category is : " + prediction);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public static void saveModel(Classifier model, String Name){
        try {
            SerializationHelper.write(Name, model);
            System.out.println("Model was saved successfully as '" + Name + "'");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Object readModel(String path){
        Object model = null;
        try {
            model = SerializationHelper.read(path);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return model;
    }
}