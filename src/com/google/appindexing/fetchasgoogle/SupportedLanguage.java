/*
 * Copyright (C) 2015 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.google.appindexing.fetchasgoogle;

import com.google.api.client.util.Lists;

import java.util.List;

/**
 * Languages supported by Fetch as Google backend server.
 */
public class SupportedLanguage {

  public static class Language {
    private String myCode;
    private String myName;
    private String myIsoCode;

    public Language(String code, String name, String isoCode) {
      myCode = code;
      myName = name;
      myIsoCode = isoCode;
    }

    public String getCode() {
      return myCode;
    }

    public String getName() {
      return myName;
    }

    public String getIsoCode() {
      return myIsoCode;
    }

    public String getDisplayName() {
      return String.format("%s (%s)", myName, myIsoCode);
    }
  }

  private static final List<Language> mySupportedLanguage;
  static Language myDefaultLanguage;

  static {
    // This list matches an internal list used by Fetch as Google backend server.
    myDefaultLanguage = new Language("ENGLISH", "English", "en");
    mySupportedLanguage = Lists.newArrayList();
    mySupportedLanguage.add(myDefaultLanguage);
    mySupportedLanguage.add(new Language("DANISH", "Danish", "da"));
    mySupportedLanguage.add(new Language("DUTCH", "Dutch", "nl"));
    mySupportedLanguage.add(new Language("FINNISH", "Finnish", "fi"));
    mySupportedLanguage.add(new Language("FRENCH", "French", "fr"));
    mySupportedLanguage.add(new Language("GERMAN", "German", "de"));
    mySupportedLanguage.add(new Language("HEBREW", "Hebrew", "iw"));
    mySupportedLanguage.add(new Language("ITALIAN", "Italian", "it"));
    mySupportedLanguage.add(new Language("JAPANESE", "Japanese", "ja"));
    mySupportedLanguage.add(new Language("KOREAN", "Korean", "ko"));
    mySupportedLanguage.add(new Language("NORWEGIAN", "Norwegian", "no"));
    mySupportedLanguage.add(new Language("POLISH", "Polish", "pl"));
    mySupportedLanguage.add(new Language("PORTUGUESE", "Portuguese", "pt"));
    mySupportedLanguage.add(new Language("RUSSIAN", "Russian", "ru"));
    mySupportedLanguage.add(new Language("SPANISH", "Spanish", "es"));
    mySupportedLanguage.add(new Language("SWEDISH", "Swedish", "sv"));
    mySupportedLanguage.add(new Language("CHINESE", "Chinese", "zh"));
    mySupportedLanguage.add(new Language("CZECH", "Czech", "cs"));
    mySupportedLanguage.add(new Language("GREEK", "Greek", "el"));
    mySupportedLanguage.add(new Language("ICELANDIC", "Icelandic", "is"));
    mySupportedLanguage.add(new Language("LATVIAN", "Latvian", "lv"));
    mySupportedLanguage.add(new Language("LITHUANIAN", "Lithuanian", "lt"));
    mySupportedLanguage.add(new Language("ROMANIAN", "Romanian", "ro"));
    mySupportedLanguage.add(new Language("HUNGARIAN", "Hungarian", "hu"));
    mySupportedLanguage.add(new Language("ESTONIAN", "Estonian", "et"));
    mySupportedLanguage.add(new Language("BULGARIAN", "Bulgarian", "bg"));
    mySupportedLanguage.add(new Language("CROATIAN", "Croatian", "hr"));
    mySupportedLanguage.add(new Language("SERBIAN", "Serbian", "sr"));
    mySupportedLanguage.add(new Language("IRISH", "Irish", "ga"));
    mySupportedLanguage.add(new Language("GALICIAN", "Galician", "gl"));
    mySupportedLanguage.add(new Language("TAGALOG", "Tagalog", "tl"));
    mySupportedLanguage.add(new Language("TURKISH", "Turkish", "tr"));
    mySupportedLanguage.add(new Language("UKRAINIAN", "Ukrainian", "uk"));
    mySupportedLanguage.add(new Language("HINDI", "Hindi", "hi"));
    mySupportedLanguage.add(new Language("MACEDONIAN", "Macedonian", "mk"));
    mySupportedLanguage.add(new Language("BENGALI", "Bengali", "bn"));
    mySupportedLanguage.add(new Language("INDONESIAN", "Indonesian", "id"));
    mySupportedLanguage.add(new Language("LATIN", "Latin", "la"));
    mySupportedLanguage.add(new Language("MALAY", "Malay", "ms"));
    mySupportedLanguage.add(new Language("MALAYALAM", "Malayalam", "ml"));
    mySupportedLanguage.add(new Language("WELSH", "Welsh", "cy"));
    mySupportedLanguage.add(new Language("NEPALI", "Nepali", "ne"));
    mySupportedLanguage.add(new Language("TELUGU", "Telugu", "te"));
    mySupportedLanguage.add(new Language("ALBANIAN", "Albanian", "sq"));
    mySupportedLanguage.add(new Language("TAMIL", "Tamil", "ta"));
    mySupportedLanguage.add(new Language("BELARUSIAN", "Belarusian", "be"));
    mySupportedLanguage.add(new Language("JAVANESE", "Javanese", "jw"));
    mySupportedLanguage.add(new Language("OCCITAN", "Occitan", "oc"));
    mySupportedLanguage.add(new Language("URDU", "Urdu", "ur"));
    mySupportedLanguage.add(new Language("BIHARI", "Bihari", "bh"));
    mySupportedLanguage.add(new Language("GUJARATI", "Gujarati", "gu"));
    mySupportedLanguage.add(new Language("THAI", "Thai", "th"));
    mySupportedLanguage.add(new Language("ARABIC", "Arabic", "ar"));
    mySupportedLanguage.add(new Language("CATALAN", "Catalan", "ca"));
    mySupportedLanguage.add(new Language("ESPERANTO", "Esperanto", "eo"));
    mySupportedLanguage.add(new Language("BASQUE", "Basque", "eu"));
    mySupportedLanguage.add(new Language("INTERLINGUA", "Interlingua", "ia"));
    mySupportedLanguage.add(new Language("KANNADA", "Kannada", "kn"));
    mySupportedLanguage.add(new Language("PUNJABI", "Punjabi", "pa"));
    mySupportedLanguage.add(new Language("SCOTS_GAELIC", "Scots gaelic", "gd"));
    mySupportedLanguage.add(new Language("SWAHILI", "Swahili", "sw"));
    mySupportedLanguage.add(new Language("SLOVENIAN", "Slovenian", "sl"));
    mySupportedLanguage.add(new Language("MARATHI", "Marathi", "mr"));
    mySupportedLanguage.add(new Language("MALTESE", "Maltese", "mt"));
    mySupportedLanguage.add(new Language("VIETNAMESE", "Vietnamese", "vi"));
    mySupportedLanguage.add(new Language("FRISIAN", "Frisian", "fy"));
    mySupportedLanguage.add(new Language("SLOVAK", "Slovak", "sk"));
    mySupportedLanguage.add(new Language("CHINESE_T", "Chinese traditional", "zh-TW"));
    mySupportedLanguage.add(new Language("FAROESE", "Faroese", "fo"));
    mySupportedLanguage.add(new Language("SUNDANESE", "Sundanese", "su"));
    mySupportedLanguage.add(new Language("UZBEK", "Uzbek", "uz"));
    mySupportedLanguage.add(new Language("AMHARIC", "Amharic", "am"));
    mySupportedLanguage.add(new Language("AZERBAIJANI", "Azerbaijani", "az"));
    mySupportedLanguage.add(new Language("GEORGIAN", "Georgian", "ka"));
    mySupportedLanguage.add(new Language("TIGRINYA", "Tigrinya", "ti"));
    mySupportedLanguage.add(new Language("PERSIAN", "Persian", "fa"));
    mySupportedLanguage.add(new Language("BOSNIAN", "Bosnian", "bs"));
    mySupportedLanguage.add(new Language("SINHALESE", "Sinhalese", "si"));
    mySupportedLanguage.add(new Language("NORWEGIAN_N", "Norwegian Nynorsk", "nn"));
    mySupportedLanguage.add(new Language("PORTUGUESE_P", "Portuguese p", "pt-PT"));
    mySupportedLanguage.add(new Language("PORTUGUESE_B", "Portuguese b", "pt-BR"));
    mySupportedLanguage.add(new Language("XHOSA", "Xhosa", "xh"));
    mySupportedLanguage.add(new Language("ZULU", "Zulu", "zu"));
    mySupportedLanguage.add(new Language("GUARANI", "Guarani", "gn"));
    mySupportedLanguage.add(new Language("SESOTHO", "Sesotho", "st"));
    mySupportedLanguage.add(new Language("TURKMEN", "Turkmen", "tk"));
    mySupportedLanguage.add(new Language("KYRGYZ", "Kyrgyz", "ky"));
    mySupportedLanguage.add(new Language("BRETON", "Breton", "br"));
    mySupportedLanguage.add(new Language("TWI", "Twi", "tw"));
    mySupportedLanguage.add(new Language("YIDDISH", "Yiddish", "yi"));
    mySupportedLanguage.add(new Language("SERBO_CROATIAN", "Serbo croatian", "sh"));
    mySupportedLanguage.add(new Language("SOMALI", "Somali", "so"));
    mySupportedLanguage.add(new Language("UIGHUR", "Uighur", "ug"));
    mySupportedLanguage.add(new Language("KURDISH", "Kurdish", "ku"));
    mySupportedLanguage.add(new Language("MONGOLIAN", "Mongolian", "mn"));
    mySupportedLanguage.add(new Language("ARMENIAN", "Armenian", "hy"));
    mySupportedLanguage.add(new Language("LAOTHIAN", "Laothian", "lo"));
    mySupportedLanguage.add(new Language("SINDHI", "Sindhi", "sd"));
    mySupportedLanguage.add(new Language("RHAETO_ROMANCE", "Rhaeto romance", "rm"));
    mySupportedLanguage.add(new Language("AFRIKAANS", "Afrikaans", "af"));
    mySupportedLanguage.add(new Language("LUXEMBOURGISH", "Luxembourgish", "lb"));
    mySupportedLanguage.add(new Language("BURMESE", "Burmese", "my"));
    mySupportedLanguage.add(new Language("KHMER", "Khmer", "km"));
    mySupportedLanguage.add(new Language("TIBETAN", "Tibetan", "bo"));
    mySupportedLanguage.add(new Language("DHIVEHI", "Dhivehi", "dv"));
    mySupportedLanguage.add(new Language("CHEROKEE", "Cherokee", "chr"));
    mySupportedLanguage.add(new Language("SYRIAC", "Syriac", "syr"));
    mySupportedLanguage.add(new Language("LIMBU", "Limbu", "sit-NP"));
    mySupportedLanguage.add(new Language("ORIYA", "Oriya", "or"));
    mySupportedLanguage.add(new Language("ASSAMESE", "Assamese", "as"));
    mySupportedLanguage.add(new Language("CORSICAN", "Corsican", "co"));
    mySupportedLanguage.add(new Language("INTERLINGUE", "Interlingue", "ie"));
    mySupportedLanguage.add(new Language("KAZAKH", "Kazakh", "kk"));
    mySupportedLanguage.add(new Language("LINGALA", "Lingala", "ln"));
    mySupportedLanguage.add(new Language("MOLDAVIAN", "Moldavian", "mo"));
    mySupportedLanguage.add(new Language("PASHTO", "Pashto", "ps"));
    mySupportedLanguage.add(new Language("QUECHUA", "Quechua", "qu"));
    mySupportedLanguage.add(new Language("SHONA", "Shona", "sn"));
    mySupportedLanguage.add(new Language("TAJIK", "Tajik", "tg"));
    mySupportedLanguage.add(new Language("TATAR", "Tatar", "tt"));
    mySupportedLanguage.add(new Language("TONGA", "Tonga", "to"));
    mySupportedLanguage.add(new Language("YORUBA", "Yoruba", "yo"));
    mySupportedLanguage.add(new Language("CREOLES_AND_PIDGINS_ENGLISH_BASED", "Creoles and pidgins english based", "cpe"));
    mySupportedLanguage.add(new Language("CREOLES_AND_PIDGINS_FRENCH_BASED", "Creoles and pidgins french based", "cpf"));
    mySupportedLanguage.add(new Language("CREOLES_AND_PIDGINS_PORTUGUESE_BASED", "Creoles and pidgins portuguese based", "cpp"));
    mySupportedLanguage.add(new Language("CREOLES_AND_PIDGINS_OTHER", "Creoles and pidgins other", "crp"));
    mySupportedLanguage.add(new Language("MAORI", "Maori", "mi"));
    mySupportedLanguage.add(new Language("WOLOF", "Wolof", "wo"));
    mySupportedLanguage.add(new Language("ABKHAZIAN", "Abkhazian", "ab"));
    mySupportedLanguage.add(new Language("AFAR", "Afar", "aa"));
    mySupportedLanguage.add(new Language("AYMARA", "Aymara", "ay"));
    mySupportedLanguage.add(new Language("BASHKIR", "Bashkir", "ba"));
    mySupportedLanguage.add(new Language("BISLAMA", "Bislama", "bi"));
    mySupportedLanguage.add(new Language("DZONGKHA", "Dzongkha", "dz"));
    mySupportedLanguage.add(new Language("FIJIAN", "Fijian", "fj"));
    mySupportedLanguage.add(new Language("GREENLANDIC", "Greenlandic", "kl"));
    mySupportedLanguage.add(new Language("HAUSA", "Hausa", "ha"));
    mySupportedLanguage.add(new Language("HAITIAN_CREOLE", "Haitian creole", "ht"));
    mySupportedLanguage.add(new Language("INUPIAK", "Inupiak", "ik"));
    mySupportedLanguage.add(new Language("INUKTITUT", "Inuktitut", "iu"));
    mySupportedLanguage.add(new Language("KASHMIRI", "Kashmiri", "ks"));
    mySupportedLanguage.add(new Language("KINYARWANDA", "Kinyarwanda", "rw"));
    mySupportedLanguage.add(new Language("MALAGASY", "Malagasy", "mg"));
    mySupportedLanguage.add(new Language("NAURU", "Nauru", "na"));
    mySupportedLanguage.add(new Language("OROMO", "Oromo", "om"));
    mySupportedLanguage.add(new Language("RUNDI", "Rundi", "rn"));
    mySupportedLanguage.add(new Language("SAMOAN", "Samoan", "sm"));
    mySupportedLanguage.add(new Language("SANGO", "Sango", "sg"));
    mySupportedLanguage.add(new Language("SANSKRIT", "Sanskrit", "sa"));
    mySupportedLanguage.add(new Language("SISWANT", "Siswant", "ss"));
    mySupportedLanguage.add(new Language("TSONGA", "Tsonga", "ts"));
    mySupportedLanguage.add(new Language("TSWANA", "Tswana", "tn"));
    mySupportedLanguage.add(new Language("VOLAPUK", "Volapuk", "vo"));
    mySupportedLanguage.add(new Language("ZHUANG", "Zhuang", "za"));
    mySupportedLanguage.add(new Language("KHASI", "Khasi", "kha"));
    mySupportedLanguage.add(new Language("SCOTS", "Scots", "sco"));
    mySupportedLanguage.add(new Language("GANDA", "Ganda", "lg"));
    mySupportedLanguage.add(new Language("MANX", "Manx", "gv"));
    mySupportedLanguage.add(new Language("MONTENEGRIN", "Montenegrin", "sr-ME"));
    mySupportedLanguage.add(new Language("AKAN", "Akan", "ak"));
    mySupportedLanguage.add(new Language("IGBO", "Igbo", "ig"));
    mySupportedLanguage.add(new Language("MAURITIAN_CREOLE", "Mauritian creole", "mfe"));
    mySupportedLanguage.add(new Language("HAWAIIAN", "Hawaiian", "haw"));
    mySupportedLanguage.add(new Language("CEBUANO", "Cebuano", "ceb"));
    mySupportedLanguage.add(new Language("EWE", "Ewe", "ee"));
    mySupportedLanguage.add(new Language("GA", "Ga", "gaa"));
    mySupportedLanguage.add(new Language("HMONG", "Hmong", "hmn"));
    mySupportedLanguage.add(new Language("KRIO", "Krio", "kri"));
    mySupportedLanguage.add(new Language("LOZI", "Lozi", "loz"));
    mySupportedLanguage.add(new Language("LUBA_LULUA", "Luba lulua", "lua"));
    mySupportedLanguage.add(new Language("LUO_KENYA_AND_TANZANIA", "Luo kenya and tanzania", "luo"));
    mySupportedLanguage.add(new Language("NEWARI", "Newari", "new"));
    mySupportedLanguage.add(new Language("NYANJA", "Nyanja", "ny"));
    mySupportedLanguage.add(new Language("OSSETIAN", "Ossetian", "os"));
    mySupportedLanguage.add(new Language("PAMPANGA", "Pampanga", "pam"));
    mySupportedLanguage.add(new Language("PEDI", "Pedi", "nso"));
    mySupportedLanguage.add(new Language("RAJASTHANI", "Rajasthani", "raj"));
    mySupportedLanguage.add(new Language("SESELWA_CREOLE_FRENCH", "Seselwa creole french", "crs"));
    mySupportedLanguage.add(new Language("TUMBUKA", "Tumbuka", "tum"));
    mySupportedLanguage.add(new Language("VENDA", "Venda", "ve"));
    mySupportedLanguage.add(new Language("WARAY_PHILIPPINES", "Waray philippines", "war"));
  }

  static public List<Language> getSupportedLanguage() {
    return mySupportedLanguage;
  }

  static public Language getDefaultLanguage() {
    return myDefaultLanguage;
  }
}

