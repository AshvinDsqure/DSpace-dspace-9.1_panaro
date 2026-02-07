/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.utils;

import java.util.HashMap;
import java.util.Map;

public class CountryMap {

    public static String getShortName(String fullCountryName) {
        // Predefined map of country names and their abbreviations

        if(fullCountryName!=null) {
            Map<String, String> countryMap = new HashMap<>();
            countryMap.put("Afghanistan", "AF");
            countryMap.put("Albania", "AL");
            countryMap.put("Algeria", "DZ");
            countryMap.put("Andorra", "AD");
            countryMap.put("Angola", "AO");
            countryMap.put("Antigua and Barbuda", "AG");
            countryMap.put("Argentina", "AR");
            countryMap.put("Armenia", "AM");
            countryMap.put("Australia", "AU");
            countryMap.put("Austria", "AT");
            countryMap.put("Azerbaijan", "AZ");
            countryMap.put("Bahamas", "BS");
            countryMap.put("Bahrain", "BH");
            countryMap.put("Bangladesh", "BD");
            countryMap.put("Barbados", "BB");
            countryMap.put("Belarus", "BY");
            countryMap.put("Belgium", "BE");
            countryMap.put("Belize", "BZ");
            countryMap.put("Benin", "BJ");
            countryMap.put("Bhutan", "BT");
            countryMap.put("Bolivia", "BO");
            countryMap.put("Bosnia and Herzegovina", "BA");
            countryMap.put("Botswana", "BW");
            countryMap.put("Brazil", "BR");
            countryMap.put("Brunei Darussalam", "BN");
            countryMap.put("Bulgaria", "BG");
            countryMap.put("Burkina Faso", "BF");
            countryMap.put("Burundi", "BI");
            countryMap.put("Cabo Verde", "CV");
            countryMap.put("Cambodia", "KH");
            countryMap.put("Cameroon", "CM");
            countryMap.put("Canada", "CA");
            countryMap.put("Central African Republic", "CF");
            countryMap.put("Chad", "TD");
            countryMap.put("Chile", "CL");
            countryMap.put("China", "CN");
            countryMap.put("Colombia", "CO");
            countryMap.put("Comoros", "KM");
            countryMap.put("Congo", "CG");
            countryMap.put("Costa Rica", "CR");
            countryMap.put("Croatia", "HR");
            countryMap.put("Cuba", "CU");
            countryMap.put("Cyprus", "CY");
            countryMap.put("Czech Republic", "CZ");
            countryMap.put("Democratic Republic of the Congo", "CD");
            countryMap.put("Denmark", "DK");
            countryMap.put("Djibouti", "DJ");
            countryMap.put("Dominica", "DM");
            countryMap.put("Dominican Republic", "DO");
            countryMap.put("Ecuador", "EC");
            countryMap.put("Egypt", "EG");
            countryMap.put("El Salvador", "SV");
            countryMap.put("Equatorial Guinea", "GQ");
            countryMap.put("Eritrea", "ER");
            countryMap.put("Estonia", "EE");
            countryMap.put("Eswatini", "SZ");
            countryMap.put("Ethiopia", "ET");
            countryMap.put("Fiji", "FJ");
            countryMap.put("Finland", "FI");
            countryMap.put("France", "FR");
            countryMap.put("Gabon", "GA");
            countryMap.put("Gambia", "GM");
            countryMap.put("Georgia", "GE");
            countryMap.put("Germany", "DE");
            countryMap.put("Ghana", "GH");
            countryMap.put("Greece", "GR");
            countryMap.put("Grenada", "GD");
            countryMap.put("Guatemala", "GT");
            countryMap.put("Guinea", "GN");
            countryMap.put("Guinea-Bissau", "GW");
            countryMap.put("Guyana", "GY");
            countryMap.put("Haiti", "HT");
            countryMap.put("Honduras", "HN");
            countryMap.put("Hungary", "HU");
            countryMap.put("Iceland", "IS");
            countryMap.put("India", "IN");
            countryMap.put("Indonesia", "ID");
            countryMap.put("Iran", "IR");
            countryMap.put("Iraq", "IQ");
            countryMap.put("Ireland", "IE");
            countryMap.put("Israel", "IL");
            countryMap.put("Italy", "IT");
            countryMap.put("Jamaica", "JM");
            countryMap.put("Japan", "JP");
            countryMap.put("Jordan", "JO");
            countryMap.put("Kazakhstan", "KZ");
            countryMap.put("Kenya", "KE");
            countryMap.put("Kiribati", "KI");
            countryMap.put("Korea (North)", "KP");
            countryMap.put("Korea (South)", "KR");
            countryMap.put("Kuwait", "KW");
            countryMap.put("Kyrgyzstan", "KG");
            countryMap.put("Laos", "LA");
            countryMap.put("Latvia", "LV");
            countryMap.put("Lebanon", "LB");
            countryMap.put("Lesotho", "LS");
            countryMap.put("Liberia", "LR");
            countryMap.put("Libya", "LY");
            countryMap.put("Liechtenstein", "LI");
            countryMap.put("Lithuania", "LT");
            countryMap.put("Luxembourg", "LU");
            countryMap.put("Madagascar", "MG");
            countryMap.put("Malawi", "MW");
            countryMap.put("Malaysia", "MY");
            countryMap.put("Maldives", "MV");
            countryMap.put("Mali", "ML");
            countryMap.put("Malta", "MT");
            countryMap.put("Marshall Islands", "MH");
            countryMap.put("Mauritania", "MR");
            countryMap.put("Mauritius", "MU");
            countryMap.put("Mexico", "MX");
            countryMap.put("Micronesia", "FM");
            countryMap.put("Moldova", "MD");
            countryMap.put("Monaco", "MC");
            countryMap.put("Mongolia", "MN");
            countryMap.put("Montenegro", "ME");
            countryMap.put("Morocco", "MA");
            countryMap.put("Mozambique", "MZ");
            countryMap.put("Myanmar", "MM");
            countryMap.put("Namibia", "NA");
            countryMap.put("Nauru", "NR");
            countryMap.put("Nepal", "NP");
            countryMap.put("Netherlands", "NL");
            countryMap.put("New Zealand", "NZ");
            countryMap.put("Nicaragua", "NI");
            countryMap.put("Niger", "NE");
            countryMap.put("Nigeria", "NG");
            countryMap.put("North Macedonia", "MK");
            countryMap.put("Norway", "NO");
            countryMap.put("Oman", "OM");
            countryMap.put("Pakistan", "PK");
            countryMap.put("Palau", "PW");
            countryMap.put("Palestine", "PS");
            countryMap.put("Panama", "PA");
            countryMap.put("Papua New Guinea", "PG");
            countryMap.put("Paraguay", "PY");
            countryMap.put("Peru", "PE");
            countryMap.put("Philippines", "PH");
            countryMap.put("Poland", "PL");
            countryMap.put("Portugal", "PT");
            countryMap.put("Qatar", "QA");
            countryMap.put("Romania", "RO");
            countryMap.put("Russia", "RU");
            countryMap.put("Rwanda", "RW");
            countryMap.put("Saint Kitts and Nevis", "KN");
            countryMap.put("Saint Lucia", "LC");
            countryMap.put("Saint Vincent and the Grenadines", "VC");
            countryMap.put("Samoa", "WS");
            countryMap.put("San Marino", "SM");
            countryMap.put("Sao Tome and Principe", "ST");
            countryMap.put("Saudi Arabia", "SA");
            countryMap.put("Senegal", "SN");
            countryMap.put("Serbia", "RS");
            countryMap.put("Seychelles", "SC");
            countryMap.put("Sierra Leone", "SL");
            countryMap.put("Singapore", "SG");
            countryMap.put("Slovakia", "SK");
            countryMap.put("Slovenia", "SI");
            countryMap.put("Solomon Islands", "SB");
            countryMap.put("Somalia", "SO");
            countryMap.put("South Africa", "ZA");
            countryMap.put("South Sudan", "SS");
            countryMap.put("Spain", "ES");
            countryMap.put("Sri Lanka", "LK");
            countryMap.put("Sudan", "SD");
            countryMap.put("Suriname", "SR");
            countryMap.put("Sweden", "SE");
            countryMap.put("Switzerland", "CH");
            countryMap.put("Syria", "SY");
            countryMap.put("Taiwan", "TW");
            countryMap.put("Taiwan", "TW");
            countryMap.put("Tajikistan", "TJ");
            countryMap.put("Tanzania", "TZ");
            countryMap.put("Thailand", "TH");
            countryMap.put("Togo", "TG");
            countryMap.put("Tonga", "TO");
            countryMap.put("Trinidad and Tobago", "TT");
            countryMap.put("Tunisia", "TN");
            countryMap.put("Turkey", "TR");
            countryMap.put("Turkmenistan", "TM");
            countryMap.put("Tuvalu", "TV");
            countryMap.put("Uganda", "UG");
            countryMap.put("Ukraine", "UA");
            countryMap.put("United Arab Emirates", "AE");
            countryMap.put("United Kingdom", "GB");
            countryMap.put("United States", "US");
            countryMap.put("Uruguay", "UY");
            countryMap.put("Uzbekistan", "UZ");
            countryMap.put("Vanuatu", "VU");
            countryMap.put("Vatican City", "VA");
            countryMap.put("Venezuela", "VE");
            countryMap.put("Vietnam", "VN");
            countryMap.put("Yemen", "YE");
            countryMap.put("Zambia", "ZM");
            countryMap.put("Zimbabwe", "ZW");

            // Add more countries as needed
            // Look up the country in the map
            String shortName = countryMap.get(fullCountryName);
            // Return the short name or a default value if not found
            return shortName != null ? shortName : fullCountryName;
        }else {
            return fullCountryName;
        }
    }
}
