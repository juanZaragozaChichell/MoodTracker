package com.example.moodtracker

import java.util.Locale

enum class AnalysisRange {
    LAST_N_DAYS,
    LAST_WEEK,
    LAST_MONTH,
    LAST_YEAR,
    BETWEEN_DATES
}

enum class AppLanguage(
    val flagResId: Int,
    val shortCode: String,
    val displayName: String
) {
    ES(R.drawable.flag_es, "ES", "Español"),
    EN(R.drawable.flag_en, "EN", "English"),
    VA(R.drawable.flag_va, "VA", "Valencià"),
    GL(R.drawable.flag_gl, "GL", "Galego"),
    EU(R.drawable.flag_eu, "EU", "Euskara");

    companion object {
        fun fromSystem(): AppLanguage {
            val locale = Locale.getDefault()
            val tag = locale.toLanguageTag().lowercase(Locale.US)
            return when {
                locale.language.equals("gl", ignoreCase = true) -> GL
                locale.language.equals("eu", ignoreCase = true) -> EU
                locale.language.equals("ca", ignoreCase = true) -> VA
                tag.contains("valencia") || tag.contains("valencian") -> VA
                locale.language.equals("es", ignoreCase = true) -> ES
                else -> EN
            }
        }
    }
}

data class AppText(
    val language: AppLanguage,
    val languageName: String,
    val switchLanguage: String,
    val appTitle: String,
    val missedDayTitle: String,
    val missedDayBody: String,
    val fillYesterday: String,
    val skip: String,
    val visualizeProgress: String,
    val selectAnalysisRange: String,
    val numberOfDays: String,
    val startDate: String,
    val endDate: String,
    val analyze: String,
    val cancel: String,
    val step: String,
    val of: String,
    val objectiveInputs: String,
    val beforeReflection: String,
    val dailyReflection: String,
    val afterReflection: String,
    val vitality: String,
    val sleepQuality: String,
    val energyLevel: String,
    val exerciseToday: String,
    val socialAndAnxiety: String,
    val anxiety: String,
    val desiredSocialBattery: String,
    val weather: String,
    val sunny: String,
    val cloudy: String,
    val rainy: String,
    val snowy: String,
    val objectiveNotes: String,
    val specialEvents: String,
    val foodAndDrinks: String,
    val happyAndCheerful: String,
    val happy: String,
    val cheerful: String,
    val reflectOnTheDay: String,
    val reflection: String,
    val happyAndCheerfulAgain: String,
    val happyAfterReflection: String,
    val cheerfulAfterReflection: String,
    val perceptionShift: String,
    val happyChange: String,
    val cheerfulChange: String,
    val back: String,
    val next: String,
    val save: String,
    val export: String,
    val search: String,
    val searchEntries: String,
    val searchPlaceholder: String,
    val recentEntries: String,
    val noSearchResults: String,
    val noEntriesYet: String,
    val reflectionPreviewEmpty: String,
    val objectiveNotesPreview: String,
    val foodPreview: String,
    val to: String,
    val invalidNumber: String,
    val analytics: String,
    val showCorrelations: String,
    val showTrends: String,
    val correlationComparisons: String,
    val metricTrends: String,
    val legend: String,
    val addCorrelation: String,
    val xVariable: String,
    val yVariable: String,
    val chooseDifferentVariables: String,
    val add: String,
    val tapDataPoint: String,
    val samplePearson: String,
    val undefined: String,
    val weatherEncoding: String,
    val trendNote: String
) {
    fun analysisRangeLabel(range: AnalysisRange): String {
        return when (language) {
            AppLanguage.ES -> when (range) {
                AnalysisRange.LAST_N_DAYS -> "Últimos N días"
                AnalysisRange.LAST_WEEK -> "Última semana"
                AnalysisRange.LAST_MONTH -> "Último mes"
                AnalysisRange.LAST_YEAR -> "Último año"
                AnalysisRange.BETWEEN_DATES -> "Entre fechas"
            }
            AppLanguage.EN -> when (range) {
                AnalysisRange.LAST_N_DAYS -> "Last N Days"
                AnalysisRange.LAST_WEEK -> "Last Week"
                AnalysisRange.LAST_MONTH -> "Last Month"
                AnalysisRange.LAST_YEAR -> "Last Year"
                AnalysisRange.BETWEEN_DATES -> "Between Dates"
            }
            AppLanguage.VA -> when (range) {
                AnalysisRange.LAST_N_DAYS -> "Últims N dies"
                AnalysisRange.LAST_WEEK -> "Última setmana"
                AnalysisRange.LAST_MONTH -> "Últim mes"
                AnalysisRange.LAST_YEAR -> "Últim any"
                AnalysisRange.BETWEEN_DATES -> "Entre dates"
            }
            AppLanguage.GL -> when (range) {
                AnalysisRange.LAST_N_DAYS -> "Últimos N días"
                AnalysisRange.LAST_WEEK -> "Última semana"
                AnalysisRange.LAST_MONTH -> "Último mes"
                AnalysisRange.LAST_YEAR -> "Último ano"
                AnalysisRange.BETWEEN_DATES -> "Entre datas"
            }
            AppLanguage.EU -> when (range) {
                AnalysisRange.LAST_N_DAYS -> "Azken N egunak"
                AnalysisRange.LAST_WEEK -> "Azken astea"
                AnalysisRange.LAST_MONTH -> "Azken hilabetea"
                AnalysisRange.LAST_YEAR -> "Azken urtea"
                AnalysisRange.BETWEEN_DATES -> "Daten artean"
            }
        }
    }

    fun metricLabel(key: String): String {
        return when (key) {
            "happy_before" -> when (language) {
                AppLanguage.ES -> "Felicidad antes"
                AppLanguage.EN -> "Happy Before"
                AppLanguage.VA -> "Felicitat abans"
                AppLanguage.GL -> "Felicidade antes"
                AppLanguage.EU -> "Poza aurretik"
            }
            "cheerful_before" -> when (language) {
                AppLanguage.ES -> "Ánimo antes"
                AppLanguage.EN -> "Cheerful Before"
                AppLanguage.VA -> "Ànim abans"
                AppLanguage.GL -> "Ánimo antes"
                AppLanguage.EU -> "Alaitasuna aurretik"
            }
            "happy_after" -> when (language) {
                AppLanguage.ES -> "Felicidad después"
                AppLanguage.EN -> "Happy After"
                AppLanguage.VA -> "Felicitat després"
                AppLanguage.GL -> "Felicidade despois"
                AppLanguage.EU -> "Poza ondoren"
            }
            "cheerful_after" -> when (language) {
                AppLanguage.ES -> "Ánimo después"
                AppLanguage.EN -> "Cheerful After"
                AppLanguage.VA -> "Ànim després"
                AppLanguage.GL -> "Ánimo despois"
                AppLanguage.EU -> "Alaitasuna ondoren"
            }
            "happy_change" -> happyChange
            "cheerful_change" -> cheerfulChange
            "sleep" -> sleepQuality
            "energy" -> energyLevel
            "social" -> when (language) {
                AppLanguage.ES -> "Batería social"
                AppLanguage.EN -> "Social Battery"
                AppLanguage.VA -> "Bateria social"
                AppLanguage.GL -> "Batería social"
                AppLanguage.EU -> "Bateria soziala"
            }
            "anxiety" -> anxiety
            "weather_index" -> when (language) {
                AppLanguage.ES -> "Clima (Soleado=1..Nevado=4)"
                AppLanguage.EN -> "Weather (Sunny=1..Snowy=4)"
                AppLanguage.VA -> "Temps (Assolellat=1..Nevat=4)"
                AppLanguage.GL -> "Tempo (Soleado=1..Nevado=4)"
                AppLanguage.EU -> "Eguraldia (Eguzkitsua=1..Elurtsua=4)"
            }
            else -> key
        }
    }
}

fun appText(language: AppLanguage): AppText {
    return when (language) {
        AppLanguage.ES -> AppText(
            language = AppLanguage.ES,
            languageName = "Español",
            switchLanguage = "Seleccionar idioma",
            appTitle = "Mood Tracker",
            missedDayTitle = "¿Te saltaste un día?",
            missedDayBody = "Parece que ayer no registraste tu estado de ánimo. ¿Quieres hacerlo ahora?",
            fillYesterday = "Rellenar ayer",
            skip = "Saltar",
            visualizeProgress = "Visualizar progreso",
            selectAnalysisRange = "Selecciona el rango:",
            numberOfDays = "Número de días",
            startDate = "Fecha inicial (AAAA-MM-DD)",
            endDate = "Fecha final (AAAA-MM-DD)",
            analyze = "Analizar",
            cancel = "Cancelar",
            step = "Paso",
            of = "de",
            objectiveInputs = "Datos objetivos",
            beforeReflection = "Antes de reflexionar",
            dailyReflection = "Reflexión diaria",
            afterReflection = "Después de reflexionar",
            vitality = "Vitalidad",
            sleepQuality = "Calidad del sueño",
            energyLevel = "Nivel de energía",
            exerciseToday = "¿Ejercicio hoy?",
            socialAndAnxiety = "Social y ansiedad",
            anxiety = "Ansiedad",
            desiredSocialBattery = "Batería social deseada",
            weather = "Clima",
            sunny = "Soleado",
            cloudy = "Nublado",
            rainy = "Lluvioso",
            snowy = "Nevado",
            objectiveNotes = "Notas objetivas",
            specialEvents = "Eventos especiales",
            foodAndDrinks = "Comida y bebida",
            happyAndCheerful = "Felicidad y ánimo",
            happy = "Feliz",
            cheerful = "Animado",
            reflectOnTheDay = "Reflexiona sobre el día",
            reflection = "Reflexión",
            happyAndCheerfulAgain = "Felicidad y ánimo otra vez",
            happyAfterReflection = "Feliz después de reflexionar",
            cheerfulAfterReflection = "Animado después de reflexionar",
            perceptionShift = "Cambio de percepción",
            happyChange = "Cambio de felicidad",
            cheerfulChange = "Cambio de ánimo",
            back = "Atrás",
            next = "Siguiente",
            save = "Guardar",
            export = "Exportar",
            search = "Buscar",
            searchEntries = "Buscar entradas",
            searchPlaceholder = "Reflexión, comida, evento, clima...",
            recentEntries = "Entradas recientes",
            noSearchResults = "No hay resultados para esa búsqueda.",
            noEntriesYet = "Aún no hay entradas.",
            reflectionPreviewEmpty = "Sin reflexión",
            objectiveNotesPreview = "Notas",
            foodPreview = "Comida",
            to = "a",
            invalidNumber = "Introduce un número válido.",
            analytics = "Analítica",
            showCorrelations = "Ver correlaciones",
            showTrends = "Ver tendencias",
            correlationComparisons = "Comparaciones de correlación",
            metricTrends = "Tendencias",
            legend = "Leyenda",
            addCorrelation = "Añadir correlación",
            xVariable = "Variable X",
            yVariable = "Variable Y",
            chooseDifferentVariables = "Elige dos variables diferentes.",
            add = "Añadir",
            tapDataPoint = "Toca un punto para ver detalles",
            samplePearson = "Coeficiente de correlación de Pearson (r)",
            undefined = "indefinido",
            weatherEncoding = "Codificación del clima: Soleado=1, Nublado=2, Lluvioso=3, Nevado=4.",
            trendNote = "Nota: el estado de ánimo antes/después, sueño, energía, social y cambio de ánimo se muestran en un eje común de -5 a +5. Los cambios se escalan desde su rango real de -10 a +10. La ansiedad usa su escala real de 0 a 5. Toca los puntos para ver los valores reales."
        )
        AppLanguage.EN -> AppText(
            language = AppLanguage.EN,
            languageName = "English",
            switchLanguage = "Select language",
            appTitle = "Mood Tracker",
            missedDayTitle = "Missed a day?",
            missedDayBody = "It looks like you didn't log your mood yesterday. Would you like to do that now?",
            fillYesterday = "Fill Yesterday",
            skip = "Skip",
            visualizeProgress = "Visualize Progress",
            selectAnalysisRange = "Select analysis range:",
            numberOfDays = "Number of days",
            startDate = "Start Date (YYYY-MM-DD)",
            endDate = "End Date (YYYY-MM-DD)",
            analyze = "Analyze",
            cancel = "Cancel",
            step = "Step",
            of = "of",
            objectiveInputs = "Objective inputs",
            beforeReflection = "Before reflection",
            dailyReflection = "Daily reflection",
            afterReflection = "After reflection",
            vitality = "Vitality",
            sleepQuality = "Sleep Quality",
            energyLevel = "Energy Level",
            exerciseToday = "Exercise Today?",
            socialAndAnxiety = "Social & Anxiety",
            anxiety = "Anxiety",
            desiredSocialBattery = "Desired Social Battery",
            weather = "Weather",
            sunny = "Sunny",
            cloudy = "Cloudy",
            rainy = "Rainy",
            snowy = "Snowy",
            objectiveNotes = "Objective Notes",
            specialEvents = "Special Events",
            foodAndDrinks = "Food & Drinks",
            happyAndCheerful = "Happy & Cheerful",
            happy = "Happy",
            cheerful = "Cheerful",
            reflectOnTheDay = "Reflect on the Day",
            reflection = "Reflection",
            happyAndCheerfulAgain = "Happy & Cheerful Again",
            happyAfterReflection = "Happy After Reflection",
            cheerfulAfterReflection = "Cheerful After Reflection",
            perceptionShift = "Perception Shift",
            happyChange = "Happy change",
            cheerfulChange = "Cheerful change",
            back = "Back",
            next = "Next",
            save = "Save",
            export = "Export",
            search = "Search",
            searchEntries = "Search Entries",
            searchPlaceholder = "Reflection, food, event, weather...",
            recentEntries = "Recent Entries",
            noSearchResults = "No results for that search.",
            noEntriesYet = "No entries yet.",
            reflectionPreviewEmpty = "No reflection",
            objectiveNotesPreview = "Notes",
            foodPreview = "Food",
            to = "to",
            invalidNumber = "Please enter a valid number.",
            analytics = "Analytics",
            showCorrelations = "Show correlations",
            showTrends = "Show trends",
            correlationComparisons = "Correlation Comparisons",
            metricTrends = "Metric Trends",
            legend = "Legend",
            addCorrelation = "Add Correlation",
            xVariable = "X Variable",
            yVariable = "Y Variable",
            chooseDifferentVariables = "Choose two different variables.",
            add = "Add",
            tapDataPoint = "Tap a data point to explore details",
            samplePearson = "Sample Pearson correlation coefficient (r)",
            undefined = "undefined",
            weatherEncoding = "Weather encoding: Sunny=1, Cloudy=2, Rainy=3, Snowy=4.",
            trendNote = "Note: Before/after mood, Sleep, Energy, Social, and mood change are shown on a shared -5 to +5 axis. Change metrics are scaled from their raw -10 to +10 range. Anxiety uses its raw 0 to 5 scale. Tap dots to view raw values."
        )
        AppLanguage.VA -> AppText(
            language = AppLanguage.VA,
            languageName = "Valencià",
            switchLanguage = "Seleccionar idioma",
            appTitle = "Mood Tracker",
            missedDayTitle = "T'has botat un dia?",
            missedDayBody = "Pareix que ahir no vas registrar el teu estat d'ànim. Vols fer-ho ara?",
            fillYesterday = "Omplir ahir",
            skip = "Ometre",
            visualizeProgress = "Visualitzar progrés",
            selectAnalysisRange = "Selecciona el rang:",
            numberOfDays = "Nombre de dies",
            startDate = "Data inicial (AAAA-MM-DD)",
            endDate = "Data final (AAAA-MM-DD)",
            analyze = "Analitzar",
            cancel = "Cancel·lar",
            step = "Pas",
            of = "de",
            objectiveInputs = "Dades objectives",
            beforeReflection = "Abans de reflexionar",
            dailyReflection = "Reflexió diària",
            afterReflection = "Després de reflexionar",
            vitality = "Vitalitat",
            sleepQuality = "Qualitat del son",
            energyLevel = "Nivell d'energia",
            exerciseToday = "Exercici hui?",
            socialAndAnxiety = "Social i ansietat",
            anxiety = "Ansietat",
            desiredSocialBattery = "Bateria social desitjada",
            weather = "Temps",
            sunny = "Assolellat",
            cloudy = "Nuvolós",
            rainy = "Plujós",
            snowy = "Nevat",
            objectiveNotes = "Notes objectives",
            specialEvents = "Esdeveniments especials",
            foodAndDrinks = "Menjar i begudes",
            happyAndCheerful = "Felicitat i ànim",
            happy = "Feliç",
            cheerful = "Animat",
            reflectOnTheDay = "Reflexiona sobre el dia",
            reflection = "Reflexió",
            happyAndCheerfulAgain = "Felicitat i ànim una altra vegada",
            happyAfterReflection = "Feliç després de reflexionar",
            cheerfulAfterReflection = "Animat després de reflexionar",
            perceptionShift = "Canvi de percepció",
            happyChange = "Canvi de felicitat",
            cheerfulChange = "Canvi d'ànim",
            back = "Arrere",
            next = "Següent",
            save = "Guardar",
            export = "Exportar",
            search = "Buscar",
            searchEntries = "Buscar entrades",
            searchPlaceholder = "Reflexió, menjar, esdeveniment, temps...",
            recentEntries = "Entrades recents",
            noSearchResults = "No hi ha resultats per a eixa busca.",
            noEntriesYet = "Encara no hi ha entrades.",
            reflectionPreviewEmpty = "Sense reflexió",
            objectiveNotesPreview = "Notes",
            foodPreview = "Menjar",
            to = "a",
            invalidNumber = "Introdueix un número vàlid.",
            analytics = "Analítica",
            showCorrelations = "Veure correlacions",
            showTrends = "Veure tendències",
            correlationComparisons = "Comparacions de correlació",
            metricTrends = "Tendències",
            legend = "Llegenda",
            addCorrelation = "Afegir correlació",
            xVariable = "Variable X",
            yVariable = "Variable Y",
            chooseDifferentVariables = "Tria dos variables diferents.",
            add = "Afegir",
            tapDataPoint = "Toca un punt per veure detalls",
            samplePearson = "Coeficient de correlació de Pearson (r)",
            undefined = "indefinit",
            weatherEncoding = "Codificació del temps: Assolellat=1, Nuvolós=2, Plujós=3, Nevat=4.",
            trendNote = "Nota: l'estat d'ànim abans/després, son, energia, social i canvi d'ànim es mostren en un eix comú de -5 a +5. Els canvis s'escalen des del seu rang real de -10 a +10. L'ansietat usa la seua escala real de 0 a 5. Toca els punts per veure els valors reals."
        )
        AppLanguage.GL -> AppText(
            language = AppLanguage.GL,
            languageName = "Galego",
            switchLanguage = "Seleccionar idioma",
            appTitle = "Mood Tracker",
            missedDayTitle = "Saltaches un día?",
            missedDayBody = "Parece que onte non rexistraches o teu estado de ánimo. Queres facelo agora?",
            fillYesterday = "Cubrir onte",
            skip = "Omitir",
            visualizeProgress = "Visualizar progreso",
            selectAnalysisRange = "Selecciona o intervalo:",
            numberOfDays = "Número de días",
            startDate = "Data inicial (AAAA-MM-DD)",
            endDate = "Data final (AAAA-MM-DD)",
            analyze = "Analizar",
            cancel = "Cancelar",
            step = "Paso",
            of = "de",
            objectiveInputs = "Datos obxectivos",
            beforeReflection = "Antes de reflexionar",
            dailyReflection = "Reflexión diaria",
            afterReflection = "Despois de reflexionar",
            vitality = "Vitalidade",
            sleepQuality = "Calidade do sono",
            energyLevel = "Nivel de enerxía",
            exerciseToday = "Exercicio hoxe?",
            socialAndAnxiety = "Social e ansiedade",
            anxiety = "Ansiedade",
            desiredSocialBattery = "Batería social desexada",
            weather = "Tempo",
            sunny = "Soleado",
            cloudy = "Anubrado",
            rainy = "Chuvioso",
            snowy = "Nevado",
            objectiveNotes = "Notas obxectivas",
            specialEvents = "Eventos especiais",
            foodAndDrinks = "Comida e bebidas",
            happyAndCheerful = "Felicidade e ánimo",
            happy = "Feliz",
            cheerful = "Animado",
            reflectOnTheDay = "Reflexiona sobre o día",
            reflection = "Reflexión",
            happyAndCheerfulAgain = "Felicidade e ánimo outra vez",
            happyAfterReflection = "Feliz despois de reflexionar",
            cheerfulAfterReflection = "Animado despois de reflexionar",
            perceptionShift = "Cambio de percepción",
            happyChange = "Cambio de felicidade",
            cheerfulChange = "Cambio de ánimo",
            back = "Atrás",
            next = "Seguinte",
            save = "Gardar",
            export = "Exportar",
            search = "Buscar",
            searchEntries = "Buscar entradas",
            searchPlaceholder = "Reflexión, comida, evento, tempo...",
            recentEntries = "Entradas recentes",
            noSearchResults = "Non hai resultados para esa busca.",
            noEntriesYet = "Aínda non hai entradas.",
            reflectionPreviewEmpty = "Sen reflexión",
            objectiveNotesPreview = "Notas",
            foodPreview = "Comida",
            to = "a",
            invalidNumber = "Introduce un número válido.",
            analytics = "Analítica",
            showCorrelations = "Ver correlacións",
            showTrends = "Ver tendencias",
            correlationComparisons = "Comparacións de correlación",
            metricTrends = "Tendencias",
            legend = "Lenda",
            addCorrelation = "Engadir correlación",
            xVariable = "Variable X",
            yVariable = "Variable Y",
            chooseDifferentVariables = "Escolle dúas variables diferentes.",
            add = "Engadir",
            tapDataPoint = "Toca un punto para ver detalles",
            samplePearson = "Coeficiente de correlación de Pearson (r)",
            undefined = "indefinido",
            weatherEncoding = "Codificación do tempo: Soleado=1, Anubrado=2, Chuvioso=3, Nevado=4.",
            trendNote = "Nota: o estado de ánimo antes/despois, sono, enerxía, social e cambio de ánimo móstranse nun eixo común de -5 a +5. Os cambios escálanse desde o seu rango real de -10 a +10. A ansiedade usa a súa escala real de 0 a 5. Toca os puntos para ver os valores reais."
        )
        AppLanguage.EU -> AppText(
            language = AppLanguage.EU,
            languageName = "Euskara",
            switchLanguage = "Hizkuntza hautatu",
            appTitle = "Mood Tracker",
            missedDayTitle = "Egun bat galdu duzu?",
            missedDayBody = "Badirudi atzo ez zenuela aldartea erregistratu. Orain egin nahi duzu?",
            fillYesterday = "Atzokoa bete",
            skip = "Saltatu",
            visualizeProgress = "Aurrerapena ikusi",
            selectAnalysisRange = "Hautatu analisi-tartea:",
            numberOfDays = "Egun kopurua",
            startDate = "Hasiera-data (UUUU-HH-EE)",
            endDate = "Amaiera-data (UUUU-HH-EE)",
            analyze = "Aztertu",
            cancel = "Utzi",
            step = "Urratsa",
            of = "/",
            objectiveInputs = "Datu objektiboak",
            beforeReflection = "Hausnartu aurretik",
            dailyReflection = "Eguneko hausnarketa",
            afterReflection = "Hausnartu ondoren",
            vitality = "Bizitasuna",
            sleepQuality = "Loaren kalitatea",
            energyLevel = "Energia-maila",
            exerciseToday = "Ariketa gaur?",
            socialAndAnxiety = "Soziala eta antsietatea",
            anxiety = "Antsietatea",
            desiredSocialBattery = "Nahi den bateria soziala",
            weather = "Eguraldia",
            sunny = "Eguzkitsua",
            cloudy = "Hodeitsua",
            rainy = "Euritsua",
            snowy = "Elurtsua",
            objectiveNotes = "Ohar objektiboak",
            specialEvents = "Gertaera bereziak",
            foodAndDrinks = "Janaria eta edariak",
            happyAndCheerful = "Poza eta alaitasuna",
            happy = "Pozik",
            cheerful = "Alai",
            reflectOnTheDay = "Hausnartu egunaz",
            reflection = "Hausnarketa",
            happyAndCheerfulAgain = "Poza eta alaitasuna berriro",
            happyAfterReflection = "Pozik hausnartu ondoren",
            cheerfulAfterReflection = "Alai hausnartu ondoren",
            perceptionShift = "Pertzepzio-aldaketa",
            happyChange = "Pozaren aldaketa",
            cheerfulChange = "Alaitasunaren aldaketa",
            back = "Atzera",
            next = "Hurrengoa",
            save = "Gorde",
            export = "Esportatu",
            search = "Bilatu",
            searchEntries = "Sarrerak bilatu",
            searchPlaceholder = "Hausnarketa, janaria, gertaera, eguraldia...",
            recentEntries = "Azken sarrerak",
            noSearchResults = "Ez dago emaitzarik bilaketa horretarako.",
            noEntriesYet = "Oraindik ez dago sarrerarik.",
            reflectionPreviewEmpty = "Hausnarketarik ez",
            objectiveNotesPreview = "Oharrak",
            foodPreview = "Janaria",
            to = "tik",
            invalidNumber = "Sartu zenbaki baliozko bat.",
            analytics = "Analitika",
            showCorrelations = "Korrelazioak ikusi",
            showTrends = "Joerak ikusi",
            correlationComparisons = "Korrelazio-konparazioak",
            metricTrends = "Joerak",
            legend = "Legenda",
            addCorrelation = "Korrelazioa gehitu",
            xVariable = "X aldagaia",
            yVariable = "Y aldagaia",
            chooseDifferentVariables = "Aukeratu bi aldagai desberdin.",
            add = "Gehitu",
            tapDataPoint = "Ukitu puntu bat xehetasunak ikusteko",
            samplePearson = "Pearsonen korrelazio-koefizientea (r)",
            undefined = "definitu gabe",
            weatherEncoding = "Eguraldi-kodeketa: Eguzkitsua=1, Hodeitsua=2, Euritsua=3, Elurtsua=4.",
            trendNote = "Oharra: hausnartu aurreko/ondorengo aldartea, loa, energia, soziala eta aldarte-aldaketa -5etik +5era doan ardatz komun batean erakusten dira. Aldaketak -10etik +10era duten benetako tartetik eskalatzen dira. Antsietateak 0tik 5era duen benetako eskala erabiltzen du. Ukitu puntuak benetako balioak ikusteko."
        )
    }
}
