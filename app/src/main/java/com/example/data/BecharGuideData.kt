package com.example.data

import com.example.R

object BecharGuideData {
    private val imgHero = R.drawable.img_hero_bechar_1798018173244
    private val imgSport = R.drawable.img_facility_sport_1798018173443
    private val imgPool = R.drawable.img_facility_pool_1798018174863
    private val imgYouth = R.drawable.img_facility_youth_1798018173962
    private val imgIndoorHall = R.drawable.img_fac_indoor_hall_1798019571016
    private val imgYouthHostel = R.drawable.img_fac_youth_hostel_1798019572320
    private val imgCombatHall = R.drawable.img_fac_combat_hall_1798019571426
    private val imgRoboticsLab = R.drawable.img_fac_robotics_lab_1798019573499
    private val imgTennisCourts = R.drawable.img_fac_tennis_courts_1798019572937
    private val imgOutdoorPool = R.drawable.img_fac_outdoor_pool_1798019588476
    private val imgYouthHouse = R.drawable.img_fac_youth_house_1798019589032
    private val imgAstronomyClub = R.drawable.img_fac_astronomy_club_1798019589289
    private val imgEcoCamp = R.drawable.img_fac_eco_camp_1798019589329
    private val imgFutsalPitch = R.drawable.img_fac_futsal_pitch_1798019590730
    private val imgLibraryHall = R.drawable.img_fac_library_hall_1798019612429
    private val imgFitnessGym = R.drawable.img_fac_fitness_gym_1798019610496
    private val imgTheaterRoom = R.drawable.img_fac_theater_room_1798019611474
    private val imgCityHostel = R.drawable.img_fac_city_hostel_1798019611910
    private val imgQuickPool = R.drawable.img_quick_pool
    private val imgQuickSport = R.drawable.img_quick_sport
    private val imgQuickTraining = R.drawable.img_quick_training
    private val imgQuickCourses = R.drawable.img_quick_courses
    private val imgCourseGroup1 = R.drawable.img_course_group_1
    private val imgCourseGroup2 = R.drawable.img_course_group_2
    private val imgCourseGroup3 = R.drawable.img_course_group_3
    private val imgCourseGroup4 = R.drawable.img_course_group_4

    // 28 bilingual youth & sports facilities across Wilaya of Bechar matching the HTML specification
    val facilities: List<Facility> = listOf(
        Facility(
            id = "fac_01",
            nameAr = "المركب الرياضي 20 أوت 1955",
            nameEn = "20 August 1955 Sports Complex",
            municipalityAr = "بشار",
            municipalityEn = "Bechar",
            category = FacilityCategory.SPORT,
            descriptionAr = "أكبر مركب رياضي في الولاية يضم ملعب كرة قدم معشوشب اصطناعياً، مضمار ألعاب القوى ومدرجات مغطاة.",
            descriptionEn = "Flagship sports complex featuring a synthetic football pitch, athletics track, and covered grandstands.",
            hoursAr = "07:00 - 22:00 يومياً",
            hoursEn = "07:00 - 22:00 Daily",
            tags = listOf("Sport", "training", "football", "athletics"),
            activitiesAr = listOf("كرة القدم", "ألعاب القوى", "التدريب البدني"),
            activitiesEn = listOf("Football", "Athletics", "Conditioning"),
            isPopular = true,
            imageRes = imgHero
        ),
        Facility(
            id = "fac_02",
            nameAr = "المسبح النصف أولمبي بشار",
            nameEn = "Bechar Semi-Olympic Pool",
            municipalityAr = "بشار",
            municipalityEn = "Bechar",
            category = FacilityCategory.SPORT,
            descriptionAr = "مسبح مغطى ومدفأ بطول 25 متراً مجهز بمدرجات ومرافق للتدريب والسباحة الحرة وتعلم السباحة.",
            descriptionEn = "Heated indoor 25m swimming pool with spectator stands, swim lessons, and competitive training lanes.",
            hoursAr = "08:00 - 20:00 (عدا الإثنين)",
            hoursEn = "08:00 - 20:00 (Closed Mon)",
            tags = listOf("Sport", "pool", "training", "swimming"),
            activitiesAr = listOf("السباحة", "مدارس السباحة", "كرة الماء"),
            activitiesEn = listOf("Swimming", "Swim School", "Water Polo"),
            isPopular = true,
            imageRes = imgPool
        ),
        Facility(
            id = "fac_03",
            nameAr = "القاعة متعددة الرياضات حي الدبدابة",
            nameEn = "Debdaba Multi-Sport Hall",
            municipalityAr = "بشار",
            municipalityEn = "Bechar",
            category = FacilityCategory.SPORT,
            descriptionAr = "قاعة عصرية مخصصة لكرة اليد، كرة السلة، الكرة الطائرة والبطولات الجهوية داخل القاعة.",
            descriptionEn = "Modern indoor arena hosting handball, basketball, volleyball, and regional indoor tournaments.",
            hoursAr = "08:30 - 21:30 يومياً",
            hoursEn = "08:30 - 21:30 Daily",
            tags = listOf("Sport", "training", "basketball", "handball", "volleyball"),
            activitiesAr = listOf("كرة اليد", "كرة السلة", "الكرة الطائرة"),
            activitiesEn = listOf("Handball", "Basketball", "Volleyball"),
            isPopular = true,
            imageRes = imgIndoorHall
        ),
        Facility(
            id = "fac_04",
            nameAr = "ديوان مؤسسات الشباب لولاية بشار",
            nameEn = "Bechar Youth Establishments Office",
            municipalityAr = "بشار",
            municipalityEn = "Bechar",
            category = FacilityCategory.MULTI_PURPOSE,
            descriptionAr = "مركز تنسيق وتنشيط الفضاءات الشبانية والملتقيات الثقافية والدورات التكوينية على مستوى الولاية.",
            descriptionEn = "Central hub coordinating youth spaces, cultural forums, and leadership workshops across Bechar.",
            hoursAr = "08:00 - 16:30 (الأحد - الخميس)",
            hoursEn = "08:00 - 16:30 (Sun - Thu)",
            tags = listOf("Multi-purpose", "courses", "youth"),
            activitiesAr = listOf("دورات تكوينية", "نوادي شبانية", "ملتقيات"),
            activitiesEn = listOf("Training Courses", "Youth Clubs", "Forums"),
            isPopular = true,
            imageRes = imgYouthHouse
        ),
        Facility(
            id = "fac_05",
            nameAr = "دار الشباب تاغيت",
            nameEn = "Taghit Youth House",
            municipalityAr = "تاغيت",
            municipalityEn = "Taghit",
            category = FacilityCategory.MULTI_PURPOSE,
            descriptionAr = "فضاء شباني نشيط بين الكثبان والواحة يحتضن الأنشطة الثقافية، الحرفية والتبادل الشبابي.",
            descriptionEn = "Vibrant oasis youth house hosting cultural programs, crafts, and inter-wilaya youth exchanges.",
            hoursAr = "09:00 - 20:00 يومياً",
            hoursEn = "09:00 - 20:00 Daily",
            tags = listOf("Multi-purpose", "tourism", "youth"),
            activitiesAr = listOf("المسرح", "الحرف التقليدية", "التبادل الشبابي"),
            activitiesEn = listOf("Theater", "Traditional Crafts", "Youth Exchange"),
            isPopular = true,
            imageRes = imgTheaterRoom
        ),
        Facility(
            id = "fac_06",
            nameAr = "بيت الشباب تاغيت",
            nameEn = "Taghit Youth Hostel",
            municipalityAr = "تاغيت",
            municipalityEn = "Taghit",
            category = FacilityCategory.TOURISM,
            descriptionAr = "مرفق إقامة وسياحة شبابية مريح لاستقبال الوفود الرياضية والرحلات الاستكشافية في تاغيت.",
            descriptionEn = "Welcoming youth hostel accommodating traveling sports teams and desert exploration groups in Taghit.",
            hoursAr = "مفتوح 24/24",
            hoursEn = "Open 24/7",
            tags = listOf("Tourism & Accommodation", "hostel", "desert"),
            activitiesAr = listOf("الإقامة", "الرحلات الصحراوية", "الاستقبال"),
            activitiesEn = listOf("Accommodation", "Desert Excursions", "Hospitality"),
            isPopular = true,
            imageRes = imgYouthHostel
        ),
        Facility(
            id = "fac_07",
            nameAr = "المركب الجواري للرياضة قنادسة",
            nameEn = "Kenadsa Neighborhood Sports Complex",
            municipalityAr = "قنادسة",
            municipalityEn = "Kenadsa",
            category = FacilityCategory.SPORT,
            descriptionAr = "فضاء رياضي جواري يضم ملعب كرة قدم مصغر وملاعب جماعية وقاعة لتقوية العضلات.",
            descriptionEn = "Community complex offering a mini-football pitch, multi-sport courts, and strength training room.",
            hoursAr = "08:00 - 21:00 يومياً",
            hoursEn = "08:00 - 21:00 Daily",
            tags = listOf("Sport", "training", "football"),
            activitiesAr = listOf("كرة القدم", "كمال الأجسام", "كرة السلة"),
            activitiesEn = listOf("Football", "Gym Training", "Basketball"),
            imageRes = imgFitnessGym
        ),
        Facility(
            id = "fac_08",
            nameAr = "المركز العلمي والترفيهي للشباب بشار",
            nameEn = "Bechar Scientific & Leisure Center",
            municipalityAr = "بشار",
            municipalityEn = "Bechar",
            category = FacilityCategory.SCIENTIFIC,
            descriptionAr = "فضاء للإعلام الآلي، الروبوتيك، التصوير والابتكار الرقمي موجه للطلبة والشباب.",
            descriptionEn = "Innovation space dedicated to computing, robotics, photography, and digital literacy for youth.",
            hoursAr = "09:00 - 18:00 (الأحد - الخميس)",
            hoursEn = "09:00 - 18:00 (Sun - Thu)",
            tags = listOf("Scientific & Educational", "robotics", "tech", "courses"),
            activitiesAr = listOf("الروبوتيك", "الإعلام الآلي", "التصوير"),
            activitiesEn = listOf("Robotics", "Computing", "Photography"),
            imageRes = imgRoboticsLab
        ),
        Facility(
            id = "fac_09",
            nameAr = "المسبح الجواري قنادسة",
            nameEn = "Kenadsa Community Pool",
            municipalityAr = "قنادسة",
            municipalityEn = "Kenadsa",
            category = FacilityCategory.SPORT,
            descriptionAr = "مسبح مخصص للشباب والأطفال لتعليم أساسيات السباحة وإقامة التربصات الصيفية.",
            descriptionEn = "Neighborhood pool supporting beginner swim lessons and seasonal youth aquatics camps.",
            hoursAr = "09:00 - 19:00 يومياً",
            hoursEn = "09:00 - 19:00 Daily",
            tags = listOf("Sport", "pool", "swimming"),
            activitiesAr = listOf("السباحة", "التنشيط الصيفي"),
            activitiesEn = listOf("Swimming", "Summer Camps"),
            imageRes = imgOutdoorPool
        ),
        Facility(
            id = "fac_10",
            nameAr = "دار الشباب العبادلة",
            nameEn = "Abadla Youth House",
            municipalityAr = "العبادلة",
            municipalityEn = "Abadla",
            category = FacilityCategory.MULTI_PURPOSE,
            descriptionAr = "مركز نشاط متعدد التخصصات يضم قاعة محاضرات، مكتبة ونوادي فنية وتكوينية.",
            descriptionEn = "Multi-disciplinary center with a lecture hall, library, and arts and skills clubs.",
            hoursAr = "08:30 - 19:30 يومياً",
            hoursEn = "08:30 - 19:30 Daily",
            tags = listOf("Multi-purpose", "courses", "youth"),
            activitiesAr = listOf("المطالعة", "الموسيقى", "التكوين"),
            activitiesEn = listOf("Reading Club", "Music", "Workshops"),
            imageRes = imgLibraryHall
        ),
        Facility(
            id = "fac_11",
            nameAr = "الملعب البلدي العبادلة",
            nameEn = "Abadla Municipal Stadium",
            municipalityAr = "العبادلة",
            municipalityEn = "Abadla",
            category = FacilityCategory.SPORT,
            descriptionAr = "ملعب كرة قدم مجهز بعشب اصطناعي وإنارة ليلية لاحتضان البطولات المحلية والتدريبات.",
            descriptionEn = "Artificial-turf football stadium with floodlights hosting local leagues and club training.",
            hoursAr = "07:30 - 22:00 يومياً",
            hoursEn = "07:30 - 22:00 Daily",
            tags = listOf("Sport", "football", "training"),
            activitiesAr = listOf("كرة القدم", "التدريب الليلي"),
            activitiesEn = listOf("Football", "Evening Training"),
            imageRes = imgSport
        ),
        Facility(
            id = "fac_12",
            nameAr = "بيت الشباب بشار وسط",
            nameEn = "Bechar Central Youth Hostel",
            municipalityAr = "بشار",
            municipalityEn = "Bechar",
            category = FacilityCategory.TOURISM,
            descriptionAr = "مؤسسة إيواء شبابية قريبة من وسط المدينة لاستقبال الجمعيات والوفود الرياضية والجامعية.",
            descriptionEn = "Centrally located youth hostel serving visiting associations, athletes, and student groups.",
            hoursAr = "مفتوح 24/24",
            hoursEn = "Open 24/7",
            tags = listOf("Tourism & Accommodation", "hostel"),
            activitiesAr = listOf("الإقامة", "الإطعام الجماعي", "قاعة اجتماعات"),
            activitiesEn = listOf("Accommodation", "Group Dining", "Meeting Hall"),
            imageRes = imgCityHostel
        ),
        Facility(
            id = "fac_13",
            nameAr = "مركب الرياضات القتالية بشار",
            nameEn = "Bechar Combat Sports Hall",
            municipalityAr = "بشار",
            municipalityEn = "Bechar",
            category = FacilityCategory.SPORT,
            descriptionAr = "قاعة متخصصة في الجيدو، الكاراتيه، التايكوندو والملاكمة بإشراف مدربين مؤهلين.",
            descriptionEn = "Specialized venue for judo, karate, taekwondo, and boxing under certified coaches.",
            hoursAr = "14:00 - 21:30 يومياً",
            hoursEn = "14:00 - 21:30 Daily",
            tags = listOf("Sport", "training", "martial"),
            activitiesAr = listOf("الجيدو", "الكاراتيه", "الملاكمة"),
            activitiesEn = listOf("Judo", "Karate", "Boxing"),
            imageRes = imgCombatHall
        ),
        Facility(
            id = "fac_14",
            nameAr = "دار الشباب بني ونيف",
            nameEn = "Beni Ounif Youth House",
            municipalityAr = "بني ونيف",
            municipalityEn = "Beni Ounif",
            category = FacilityCategory.MULTI_PURPOSE,
            descriptionAr = "فضاء ثقافي وترفيهي للشباب يشمل ورشات اللغات، الإعلام الآلي والأنشطة الرياضية الخفيفة.",
            descriptionEn = "Cultural and recreation center offering language workshops, IT clubs, and light sports.",
            hoursAr = "09:00 - 19:00 يومياً",
            hoursEn = "09:00 - 19:00 Daily",
            tags = listOf("Multi-purpose", "courses", "youth"),
            activitiesAr = listOf("اللغات", "الإعلام الآلي", "تنس الطاولة"),
            activitiesEn = listOf("Languages", "IT Club", "Table Tennis"),
            imageRes = imgYouth
        ),
        Facility(
            id = "fac_15",
            nameAr = "المسبح النصف أولمبي بني ونيف",
            nameEn = "Beni Ounif Semi-Olympic Pool",
            municipalityAr = "بني ونيف",
            municipalityEn = "Beni Ounif",
            category = FacilityCategory.SPORT,
            descriptionAr = "مسبح عصري يتيح حصة السباحة الحرة والتكوين المائي لرياضيي وشباب بلدية بني ونيف.",
            descriptionEn = "Modern aquatic facility offering open swim hours and youth coaching in Beni Ounif.",
            hoursAr = "08:30 - 19:30 يومياً",
            hoursEn = "08:30 - 19:30 Daily",
            tags = listOf("Sport", "pool", "swimming", "training"),
            activitiesAr = listOf("السباحة", "التدريب المائي"),
            activitiesEn = listOf("Swimming", "Aquatic Training"),
            imageRes = imgQuickPool
        ),
        Facility(
            id = "fac_16",
            nameAr = "بيت الشباب بني ونيف",
            nameEn = "Beni Ounif Youth Hostel",
            municipalityAr = "بني ونيف",
            municipalityEn = "Beni Ounif",
            category = FacilityCategory.TOURISM,
            descriptionAr = "نزل شباب مجهز لاستضافة الفرق الرياضية والزوار في بوابة الساورة الشمالية.",
            descriptionEn = "Youth hostel equipped to welcome visiting teams and travelers at the northern Saoura gateway.",
            hoursAr = "مفتوح 24/24",
            hoursEn = "Open 24/7",
            tags = listOf("Tourism & Accommodation", "hostel"),
            activitiesAr = listOf("الإقامة", "السياحة الشبابية"),
            activitiesEn = listOf("Lodging", "Youth Tourism"),
            imageRes = imgYouthHostel
        ),
        Facility(
            id = "fac_17",
            nameAr = "دار الشباب حي بشار الجديد",
            nameEn = "Bechar Djedid Youth House",
            municipalityAr = "بشار",
            municipalityEn = "Bechar",
            category = FacilityCategory.MULTI_PURPOSE,
            descriptionAr = "مؤسسة شبانية قريبة من الأحياء السكنية تنشط في المسرح، السمعي البصري والتكوين التطوعي.",
            descriptionEn = "Neighborhood youth house active in theater, audiovisual media, and volunteer training.",
            hoursAr = "09:00 - 20:00 يومياً",
            hoursEn = "09:00 - 20:00 Daily",
            tags = listOf("Multi-purpose", "youth", "courses"),
            activitiesAr = listOf("المسرح", "السمعي البصري", "التطوع"),
            activitiesEn = listOf("Theater", "Audiovisual", "Volunteering"),
            imageRes = imgTheaterRoom
        ),
        Facility(
            id = "fac_18",
            nameAr = "نادي الفلك والعلوم بشار",
            nameEn = "Bechar Astronomy & Science Club",
            municipalityAr = "بشار",
            municipalityEn = "Bechar",
            category = FacilityCategory.SCIENTIFIC,
            descriptionAr = "نادي علمي متخصص في رصد النجوم والاستفادة من صفاء سماء الصحراء والورشات العلمية.",
            descriptionEn = "Science club leveraging Bechar's clear desert skies for stargazing and STEM workshops.",
            hoursAr = "10:00 - 21:00",
            hoursEn = "10:00 - 21:00",
            tags = listOf("Scientific & Educational", "science", "astronomy"),
            activitiesAr = listOf("علم الفلك", "التجارب العلمية", "الخرجات الميدانية"),
            activitiesEn = listOf("Astronomy", "Science Labs", "Field Trips"),
            imageRes = imgAstronomyClub
        ),
        Facility(
            id = "fac_19",
            nameAr = "المركب الرياضي الجواري لحمر",
            nameEn = "Lahmar Neighborhood Sports Complex",
            municipalityAr = "لحمر",
            municipalityEn = "Lahmar",
            category = FacilityCategory.SPORT,
            descriptionAr = "منشأة شبانية رياضية تضم ملعب كرة قدم خماسية وقاعة تمارين بدنية للشباب.",
            descriptionEn = "Community sports complex with a 5-a-side football pitch and youth fitness studio.",
            hoursAr = "08:00 - 20:30 يومياً",
            hoursEn = "08:00 - 20:30 Daily",
            tags = listOf("Sport", "training", "football"),
            activitiesAr = listOf("كرة القدم الخماسية", "اللياقة البدنية"),
            activitiesEn = listOf("Futsal", "Fitness"),
            imageRes = imgFutsalPitch
        ),
        Facility(
            id = "fac_20",
            nameAr = "دار الشباب لحمر",
            nameEn = "Lahmar Youth House",
            municipalityAr = "لحمر",
            municipalityEn = "Lahmar",
            category = FacilityCategory.MULTI_PURPOSE,
            descriptionAr = "فضاء تنشيط وتكوين شبابي ينظم دورات مهارية وتظاهرات ثقافية موسمية.",
            descriptionEn = "Youth animation hub organizing skills workshops and seasonal cultural festivals.",
            hoursAr = "09:00 - 19:00 يومياً",
            hoursEn = "09:00 - 19:00 Daily",
            tags = listOf("Multi-purpose", "youth"),
            activitiesAr = listOf("الألعاب الفكرية", "المسرح", "الأنشطة الفنية"),
            activitiesEn = listOf("Chess & Mind Games", "Theater", "Arts"),
            imageRes = imgYouthHouse
        ),
        Facility(
            id = "fac_21",
            nameAr = "مركز التدريب والتكوين الرياضي بشار",
            nameEn = "Bechar Sports Training Center",
            municipalityAr = "بشار",
            municipalityEn = "Bechar",
            category = FacilityCategory.SCIENTIFIC,
            descriptionAr = "مرفق مخصص لتكوين المدربين والحكام وتنظيم التربصات التقنية لمختلف الاتحادات الرياضية.",
            descriptionEn = "Center for coaching clinics, referee certification, and technical sports camps.",
            hoursAr = "08:00 - 17:00 (الأحد - الخميس)",
            hoursEn = "08:00 - 17:00 (Sun - Thu)",
            tags = listOf("Scientific & Educational", "training", "courses"),
            activitiesAr = listOf("تكوين المدربين", "التحكيم", "التربصات"),
            activitiesEn = listOf("Coach Education", "Refereeing", "Training Camps"),
            imageRes = imgQuickCourses
        ),
        Facility(
            id = "fac_22",
            nameAr = "ملاعب التنس بشار",
            nameEn = "Bechar Tennis Courts",
            municipalityAr = "بشار",
            municipalityEn = "Bechar",
            category = FacilityCategory.SPORT,
            descriptionAr = "أربع ملاعب تنس خارجية مضاءة مخصصة للهواة والمدارس الرياضية والبطولات المحلية.",
            descriptionEn = "Four floodlit outdoor tennis courts serving amateurs, youth academies, and local opens.",
            hoursAr = "07:00 - 21:30 يومياً",
            hoursEn = "07:00 - 21:30 Daily",
            tags = listOf("Sport", "training", "tennis"),
            activitiesAr = listOf("التنس", "المدارس الرياضية"),
            activitiesEn = listOf("Tennis", "Youth Academy"),
            imageRes = imgTennisCourts
        ),
        Facility(
            id = "fac_23",
            nameAr = "دار الشباب المريجة",
            nameEn = "Meridja Youth House",
            municipalityAr = "المريجة",
            municipalityEn = "Meridja",
            category = FacilityCategory.MULTI_PURPOSE,
            descriptionAr = "مرفق جواري يقدم فضاءات للقاء الشباب، القراءة، التكوين والرياضة الجماعية الخفيفة.",
            descriptionEn = "Local youth facility offering reading rooms, digital access, and recreational activities.",
            hoursAr = "09:00 - 18:30 يومياً",
            hoursEn = "09:00 - 18:30 Daily",
            tags = listOf("Multi-purpose", "youth"),
            activitiesAr = listOf("القراءة", "النوادي الثقافية", "تنس الطاولة"),
            activitiesEn = listOf("Reading", "Cultural Clubs", "Table Tennis"),
            imageRes = imgLibraryHall
        ),
        Facility(
            id = "fac_24",
            nameAr = "بيت الشباب العبادلة",
            nameEn = "Abadla Youth Hostel",
            municipalityAr = "العبادلة",
            municipalityEn = "Abadla",
            category = FacilityCategory.TOURISM,
            descriptionAr = "مؤسسة إيواء شبابية مريحة تخدم الرحلات المدرسية، الجمعيات والوفود الرياضية ببلدية العبادلة.",
            descriptionEn = "Comfortable youth lodging serving school trips, clubs, and delegations visiting Abadla.",
            hoursAr = "مفتوح 24/24",
            hoursEn = "Open 24/7",
            tags = listOf("Tourism & Accommodation", "hostel"),
            activitiesAr = listOf("الإقامة", "الرحلات الجماعية"),
            activitiesEn = listOf("Accommodation", "Group Trips"),
            imageRes = imgCityHostel
        ),
        Facility(
            id = "fac_25",
            nameAr = "المسبح البلدي العبادلة",
            nameEn = "Abadla Municipal Pool",
            municipalityAr = "العبادلة",
            municipalityEn = "Abadla",
            category = FacilityCategory.SPORT,
            descriptionAr = "فضاء مائي منعش للسباحة الترفيهية وتكوين الأجيال الصاعدة في الرياضات المائية.",
            descriptionEn = "Refreshing aquatic venue supporting recreational swimming and youth water safety classes.",
            hoursAr = "09:00 - 19:30 يومياً",
            hoursEn = "09:00 - 19:30 Daily",
            tags = listOf("Sport", "pool", "swimming"),
            activitiesAr = listOf("السباحة", "الإنقاذ المائي"),
            activitiesEn = listOf("Swimming", "Water Safety"),
            imageRes = imgOutdoorPool
        ),
        Facility(
            id = "fac_26",
            nameAr = "الفضاء الرقمي للتكوين قنادسة",
            nameEn = "Kenadsa Digital Learning Hub",
            municipalityAr = "قنادسة",
            municipalityEn = "Kenadsa",
            category = FacilityCategory.SCIENTIFIC,
            descriptionAr = "قاعة رقمية مجهزة بالحواسيب والإنترنت لاحتضان الورشات التقنية وريادة الأعمال الشبابية.",
            descriptionEn = "Equipped computer and internet hub hosting tech workshops and youth entrepreneurship clinics.",
            hoursAr = "08:30 - 17:30 (الأحد - الخميس)",
            hoursEn = "08:30 - 17:30 (Sun - Thu)",
            tags = listOf("Scientific & Educational", "tech", "courses"),
            activitiesAr = listOf("التصميم", "البرمجة", "ريادة الأعمال"),
            activitiesEn = listOf("Design", "Coding", "Entrepreneurship"),
            imageRes = imgRoboticsLab
        ),
        Facility(
            id = "fac_27",
            nameAr = "دار الشباب مشرع هواري بومدين",
            nameEn = "Machraa Houari Boumediene Youth House",
            municipalityAr = "مشرع هواري بومدين",
            municipalityEn = "Machraa H. Boumediene",
            category = FacilityCategory.MULTI_PURPOSE,
            descriptionAr = "فضاء شباني متكامل يدعم المواهب الصاعدة في الأنشطة الثقافية والاجتماعية والرياضية.",
            descriptionEn = "Community youth house nurturing emerging talent across cultural, civic, and athletic programs.",
            hoursAr = "09:00 - 19:00 يومياً",
            hoursEn = "09:00 - 19:00 Daily",
            tags = listOf("Multi-purpose", "youth"),
            activitiesAr = listOf("الفنون", "الأنشطة التربوية", "الرياضة الجوارية"),
            activitiesEn = listOf("Arts", "Educational Clubs", "Local Sports"),
            imageRes = imgQuickSport
        ),
        Facility(
            id = "fac_28",
            nameAr = "مخيم الشباب السياحي عرق فراج",
            nameEn = "Erg Ferradj Youth Eco-Camp",
            municipalityAr = "عرق فراج",
            municipalityEn = "Erg Ferradj",
            category = FacilityCategory.TOURISM,
            descriptionAr = "مخيم شبابي سياحي مخصص للخرجات البيئية والرياضات الصحراوية والتخييم المنظم.",
            descriptionEn = "Youth eco-camp supporting desert sports, nature excursions, and organized camping retreats.",
            hoursAr = "موسمي • حسب الحجز",
            hoursEn = "Seasonal • By Reservation",
            tags = listOf("Tourism & Accommodation", "camp", "desert"),
            activitiesAr = listOf("التخييم", "رياضات الطبيعة", "المسارات الصحراوية"),
            activitiesEn = listOf("Camping", "Outdoor Sports", "Desert Trails"),
            imageRes = imgEcoCamp
        )
    )

    val courses: List<TrainingCourse> = listOf(
        TrainingCourse(
            id = "crs_01",
            titleAr = "دورة الذكاء الاصطناعي وتطبيقاته للشباب",
            titleEn = "Artificial Intelligence & Applications",
            dateAr = "15 - 24 جانفي 2026",
            dateEn = "Jan 15 - 24, 2026",
            locationAr = "دار الشباب القديمة بالقنادسة",
            locationEn = "Old Kenadsa Youth House",
            descriptionAr = "برنامج تطبيقي لتعلم أساسيات الذكاء الاصطناعي، أدوات التوليد الذكي وبناء مشاريع رقمية مبتكرة للشباب.",
            descriptionEn = "Hands-on course covering AI fundamentals, generative tools, and building practical youth digital projects.",
            participantsLabelAr = "36 مشاركاً",
            participantsLabelEn = "36 participants",
            imageRes = imgCourseGroup1
        ),
        TrainingCourse(
            id = "crs_02",
            titleAr = "دورة تطوير مواقع الويب",
            titleEn = "Web Development Bootcamp",
            dateAr = "02 - 06 فيفري 2026",
            dateEn = "Feb 02 - 06, 2026",
            locationAr = "دار الشباب المريجة",
            locationEn = "Meridja Youth House",
            descriptionAr = "تكوين عملي في تصميم وبرمجة مواقع الويب العصرية والمتجاوبة باستخدام HTML وCSS وJavaScript.",
            descriptionEn = "Practical training in building modern, responsive websites using HTML, CSS, and JavaScript.",
            participantsLabelAr = "28 مشاركاً",
            participantsLabelEn = "28 participants",
            imageRes = imgCourseGroup2
        ),
        TrainingCourse(
            id = "crs_03",
            titleAr = "دورة التصميم الجرافيكي والديزاين",
            titleEn = "Graphic & UI/UX Design",
            dateAr = "18 - 22 فيفري 2026",
            dateEn = "Feb 18 - 22, 2026",
            locationAr = "قاعة النشاطات المتعددة المريجة",
            locationEn = "Meridja Multi-Activity Hall",
            descriptionAr = "ورشة مكثفة لتعلم الهوية البصرية، تصميم الشعارات، واجهات التطبيقات والمحتوى الإبداعي لمنصات التواصل.",
            descriptionEn = "Intensive workshop covering visual identity, logos, app UI design, and creative social media visuals.",
            participantsLabelAr = "42 مشاركاً",
            participantsLabelEn = "42 participants",
            imageRes = imgCourseGroup3
        ),
        TrainingCourse(
            id = "crs_04",
            titleAr = "دورة الروبوتيك والبرمجة الحديثة",
            titleEn = "Robotics & Modern Coding",
            dateAr = "05 - 10 مارس 2026",
            dateEn = "Mar 05 - 10, 2026",
            locationAr = "المركب الجواري المريجة",
            locationEn = "Meridja Neighborhood Complex",
            descriptionAr = "تكوين تطبيقي في برمجة الأنظمة الذكية والروبوتات التعليمية وتطوير مهارات التفكير التقني للشباب.",
            descriptionEn = "Practical training in programming smart systems, educational robotics, and technical problem solving.",
            participantsLabelAr = "30 مشاركاً",
            participantsLabelEn = "30 participants",
            imageRes = imgCourseGroup4
        )
    )

    val sports: List<SportActivity> = listOf(
        SportActivity("sp_1", "كرة القدم", "Football", "football", imgFutsalPitch),
        SportActivity("sp_2", "السباحة", "Swimming", "pool", imgPool),
        SportActivity("sp_3", "كرة السلة واليد", "Basketball & Handball", "Sport", imgIndoorHall),
        SportActivity("sp_4", "الفنون القتالية", "Combat Sports", "martial", imgCombatHall),
        SportActivity("sp_5", "التدريب البدني", "Fitness & Training", "training", imgQuickTraining),
        SportActivity("sp_6", "التنس", "Tennis", "tennis", imgTennisCourts),
        SportActivity("sp_7", "الروبوتيك والعلوم", "Robotics & STEM", "Scientific & Educational", imgAstronomyClub),
        SportActivity("sp_8", "السياحة والتخييم", "Youth Eco-Tourism", "Tourism & Accommodation", imgEcoCamp)
    )

    fun buildGroundingContext(isArabic: Boolean): String {
        val sb = StringBuilder()
        sb.appendLine("Directory of 28 Youth & Sport Facilities in Wilaya of Bechar, Algeria:")
        facilities.forEachIndexed { idx, f ->
            sb.appendLine(
                "${idx + 1}. ${f.nameEn} (${f.nameAr}) | Municipality: ${f.municipalityEn} (${f.municipalityAr}) | " +
                    "Category: ${f.category.labelEn} | Hours: ${f.hoursEn} | " +
                    "Activities: ${f.activitiesEn.joinToString(", ")}"
            )
        }
        sb.appendLine("\nTraining Courses (4):")
        courses.forEachIndexed { idx, c ->
            sb.appendLine(
                "${idx + 1}. ${c.titleEn} (${c.titleAr}) | Date: ${c.dateEn} | Location: ${c.locationEn} | ${c.descriptionEn}"
            )
        }
        sb.appendLine(
            "\nNote on Bookings: Booking requests created in this app are saved locally on the user's device only and are not sent automatically to facility management."
        )
        sb.appendLine(
            if (isArabic) "Default response language: Arabic (unless the user writes in English)."
            else "Default response language: English (unless the user writes in Arabic)."
        )
        return sb.toString()
    }
}
