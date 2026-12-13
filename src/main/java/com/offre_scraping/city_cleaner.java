package com.offre_scraping;

import java.util.HashMap;
public class city_cleaner {
    
    public static final HashMap<String, String> CITY_REGIONS = new HashMap<>();

    static {
        CITY_REGIONS.put("casablanca", "Casablanca-Settat");
        CITY_REGIONS.put("casa", "Casablanca-Settat");
        CITY_REGIONS.put("mohammedia", "Casablanca-Settat");
        CITY_REGIONS.put("el jadida", "Casablanca-Settat");
        CITY_REGIONS.put("settat", "Casablanca-Settat");
        CITY_REGIONS.put("berrechid", "Casablanca-Settat");
        CITY_REGIONS.put("benslimane", "Casablanca-Settat");
        CITY_REGIONS.put("mediouna", "Casablanca-Settat");
        CITY_REGIONS.put("nouaceur", "Casablanca-Settat");
        CITY_REGIONS.put("nouacer", "Casablanca-Settat");
        CITY_REGIONS.put("bouskoura", "Casablanca-Settat");
        CITY_REGIONS.put("dar bouazza", "Casablanca-Settat");
        CITY_REGIONS.put("had soualem", "Casablanca-Settat");
        CITY_REGIONS.put("deroua", "Casablanca-Settat");
        CITY_REGIONS.put("tit mellil", "Casablanca-Settat");
        CITY_REGIONS.put("ain harrouda", "Casablanca-Settat");
        CITY_REGIONS.put("azemmour", "Casablanca-Settat");
        CITY_REGIONS.put("sidi bennour", "Casablanca-Settat");
        CITY_REGIONS.put("ben ahmed", "Casablanca-Settat");
        CITY_REGIONS.put("bouznika", "Casablanca-Settat");
        CITY_REGIONS.put("الدار البيضاء", "Casablanca-Settat");
        CITY_REGIONS.put("المحمدية", "Casablanca-Settat");
        CITY_REGIONS.put("الجديدة", "Casablanca-Settat");
        CITY_REGIONS.put("سطات", "Casablanca-Settat");
        CITY_REGIONS.put("برشيد", "Casablanca-Settat");

        CITY_REGIONS.put("rabat", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("sale", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("sale al jadida", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("sala al jadida", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("temara", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("skhirat", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("skhirate", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("tamesna", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("kenitra", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("sidi kacem", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("sidi slimane", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("khemisset", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("tiflet", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("souk el arbaa", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("sidi yahya du gharb", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("mehdia", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("technopolis", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("الرباط", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("سلا", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("تمارة", "Rabat-Salé-Kénitra");
        CITY_REGIONS.put("القنيطرة", "Rabat-Salé-Kénitra");

        CITY_REGIONS.put("tanger", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("tangier", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("tetouan", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("al hoceima", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("larache", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("ksar el kebir", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("chefchaouen", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("chaouen", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("ouazzane", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("fnideq", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("m'diq", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("martil", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("asilah", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("assilah", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("gueznaia", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("طنجة", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("تطوان", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("الحسيمة", "Tanger-Tétouan-Al Hoceïma");
        CITY_REGIONS.put("العرايش", "Tanger-Tétouan-Al Hoceïma");

        CITY_REGIONS.put("fes", "Fès-Meknès");
        CITY_REGIONS.put("fez", "Fès-Meknès");
        CITY_REGIONS.put("meknes", "Fès-Meknès");
        CITY_REGIONS.put("taza", "Fès-Meknès");
        CITY_REGIONS.put("sefrou", "Fès-Meknès");
        CITY_REGIONS.put("ifrane", "Fès-Meknès");
        CITY_REGIONS.put("azrou", "Fès-Meknès");
        CITY_REGIONS.put("el hajeb", "Fès-Meknès");
        CITY_REGIONS.put("taounate", "Fès-Meknès");
        CITY_REGIONS.put("boulemane", "Fès-Meknès");
        CITY_REGIONS.put("missour", "Fès-Meknès");
        CITY_REGIONS.put("moulay yacoub", "Fès-Meknès");
        CITY_REGIONS.put("فاس", "Fès-Meknès");
        CITY_REGIONS.put("مكناس", "Fès-Meknès");
        CITY_REGIONS.put("تازة", "Fès-Meknès");

        CITY_REGIONS.put("oujda", "Oriental");
        CITY_REGIONS.put("nador", "Oriental");
        CITY_REGIONS.put("berkane", "Oriental");
        CITY_REGIONS.put("taourirt", "Oriental");
        CITY_REGIONS.put("jerada", "Oriental");
        CITY_REGIONS.put("guercif", "Oriental");
        CITY_REGIONS.put("driouch", "Oriental");
        CITY_REGIONS.put("figuig", "Oriental");
        CITY_REGIONS.put("bouarfa", "Oriental");
        CITY_REGIONS.put("saidia", "Oriental");
        CITY_REGIONS.put("selouane", "Oriental");
        CITY_REGIONS.put("وجدة", "Oriental");
        CITY_REGIONS.put("الناظور", "Oriental");
        CITY_REGIONS.put("بركان", "Oriental");

        CITY_REGIONS.put("beni mellal", "Béni Mellal-Khénifra");
        CITY_REGIONS.put("khenifra", "Béni Mellal-Khénifra");
        CITY_REGIONS.put("khouribga", "Béni Mellal-Khénifra");
        CITY_REGIONS.put("fquih ben salah", "Béni Mellal-Khénifra");
        CITY_REGIONS.put("azilal", "Béni Mellal-Khénifra");
        CITY_REGIONS.put("oued zem", "Béni Mellal-Khénifra");
        CITY_REGIONS.put("kasba tadla", "Béni Mellal-Khénifra");
        CITY_REGIONS.put("boujad", "Béni Mellal-Khénifra");
        CITY_REGIONS.put("بني ملال", "Béni Mellal-Khénifra");
        CITY_REGIONS.put("خنيفرة", "Béni Mellal-Khénifra");
        CITY_REGIONS.put("خريبكة", "Béni Mellal-Khénifra");

        CITY_REGIONS.put("marrakech", "Marrakech-Safi");
        CITY_REGIONS.put("marrakesh", "Marrakech-Safi");
        CITY_REGIONS.put("safi", "Marrakech-Safi");
        CITY_REGIONS.put("essaouira", "Marrakech-Safi");
        CITY_REGIONS.put("el kelaa des sraghna", "Marrakech-Safi");
        CITY_REGIONS.put("benguerir", "Marrakech-Safi");
        CITY_REGIONS.put("ben guerir", "Marrakech-Safi");
        CITY_REGIONS.put("youssoufia", "Marrakech-Safi");
        CITY_REGIONS.put("chichaoua", "Marrakech-Safi");
        CITY_REGIONS.put("tahannaout", "Marrakech-Safi");
        CITY_REGIONS.put("tamansourt", "Marrakech-Safi");
        CITY_REGIONS.put("مراكش", "Marrakech-Safi");
        CITY_REGIONS.put("اسفي", "Marrakech-Safi");
        CITY_REGIONS.put("الصويرة", "Marrakech-Safi");

        CITY_REGIONS.put("errachidia", "Drâa-Tafilalet");
        CITY_REGIONS.put("er-rachidia", "Drâa-Tafilalet");
        CITY_REGIONS.put("ouarzazate", "Drâa-Tafilalet");
        CITY_REGIONS.put("midelt", "Drâa-Tafilalet");
        CITY_REGIONS.put("tinghir", "Drâa-Tafilalet");
        CITY_REGIONS.put("zagora", "Drâa-Tafilalet");
        CITY_REGIONS.put("erfoud", "Drâa-Tafilalet");
        CITY_REGIONS.put("rissani", "Drâa-Tafilalet");
        CITY_REGIONS.put("الرشيدية", "Drâa-Tafilalet");
        CITY_REGIONS.put("ورزازات", "Drâa-Tafilalet");

        CITY_REGIONS.put("agadir", "Souss-Massa");
        CITY_REGIONS.put("inezgane", "Souss-Massa");
        CITY_REGIONS.put("ait melloul", "Souss-Massa");
        CITY_REGIONS.put("taroudant", "Souss-Massa");
        CITY_REGIONS.put("taroudannt", "Souss-Massa");
        CITY_REGIONS.put("tiznit", "Souss-Massa");
        CITY_REGIONS.put("tata", "Souss-Massa");
        CITY_REGIONS.put("biougra", "Souss-Massa");
        CITY_REGIONS.put("drarga", "Souss-Massa");
        CITY_REGIONS.put("oulad teima", "Souss-Massa");
        CITY_REGIONS.put("اكادير", "Souss-Massa");
        CITY_REGIONS.put("تارودانت", "Souss-Massa");
        CITY_REGIONS.put("تيزنيت", "Souss-Massa");

        CITY_REGIONS.put("guelmim", "Guelmim-Oued Noun");
        CITY_REGIONS.put("tan-tan", "Guelmim-Oued Noun");
        CITY_REGIONS.put("tantan", "Guelmim-Oued Noun");
        CITY_REGIONS.put("sidi ifni", "Guelmim-Oued Noun");
        CITY_REGIONS.put("assa", "Guelmim-Oued Noun");
        CITY_REGIONS.put("كلميم", "Guelmim-Oued Noun");

        CITY_REGIONS.put("laayoune", "Laâyoune-Sakia El Hamra");
        CITY_REGIONS.put("boujdour", "Laâyoune-Sakia El Hamra");
        CITY_REGIONS.put("smara", "Laâyoune-Sakia El Hamra");
        CITY_REGIONS.put("es-semara", "Laâyoune-Sakia El Hamra");
        CITY_REGIONS.put("tarfaya", "Laâyoune-Sakia El Hamra");
        CITY_REGIONS.put("العيون", "Laâyoune-Sakia El Hamra");

        CITY_REGIONS.put("dakhla", "Dakhla-Oued Ed-Dahab");
        CITY_REGIONS.put("الداخلة", "Dakhla-Oued Ed-Dahab");
    }

    public static String clean_city(String text){
        if(text == null || text.length() <= 0) return "autre";
        return CITY_REGIONS.getOrDefault(text, "autre");
    }

}