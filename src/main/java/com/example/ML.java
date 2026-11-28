package com.example;

import java.io.File;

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
            //FilteredClassifier model = (FilteredClassifier) SerializationHelper.read("model.bin");
            Instance testData = new DenseInstance(data.numAttributes());
            testData.setDataset(data);
            testData.setValue(data.attribute("Description"),
                    "Surveillance continue des patients en réanimation, administration des traitements et perfusion, gestion des dispositifs médicaux (ventilation, monitorage), coordination avec l'équipe médicale, respect strict des protocoles d'hygiène et de sécurité. Diplôme d'État d'infirmier exigé, expérience de 2 ans en réanimation ou soins intensifs souhaitée.");

            testData.setMissing(data.attribute("Categorie"));

            double predictor = model.classifyInstance(testData);
            String prediction = data.classAttribute().value((int) predictor);

            System.out.println("The predicted category is : " + prediction);
            SerializationHelper.write("model.bin", model);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}