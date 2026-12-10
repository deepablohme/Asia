package com.example.data

import com.example.model.PartCategory
import com.example.model.PartCondition
import com.example.model.SparePart
import com.example.model.SpareShop
import com.example.model.SupplierDoc

object CatalogSeed {

    val presetVehicles = listOf(
        "Toyota Harrier 2020",
        "Nissan X-Trail T32",
        "Scania R450 / P410 Truck",
        "Howo Sinotruk 371 Dump Truck",
        "Mitsubishi Fuso Canter / Pajero",
        "Audi Q5 Quattro",
        "Mercedes-Benz C200 / Actros",
        "Mazda CX-5 / Demio",
        "Ford Ranger Wildtrak",
        "Tata Prima / Xenon",
        "Subaru Forester XT",
        "BMW 330i G20",
        "BMW X5 / X3 M-Sport",
        "Honda CR-V 2019",
        "Toyota Land Cruiser Prado",
        "Hyundai Tucson 2021"
    )

    val oemBrands = listOf(
        "Toyota",
        "Nissan",
        "Scania",
        "Howo",
        "Mitsubishi",
        "Audi",
        "Mercedes-Benz",
        "Mazda",
        "Ford",
        "Tata",
        "Subaru",
        "BMW",
        "Honda",
        "Hyundai"
    )

    val initialParts: List<SparePart> = listOf(
        SparePart(
            id = "oem_brake_01",
            nameEn = "Brembo Ceramic Brake Pads & Drilled Rotor Kit",
            nameSw = "Seti ya Pedi za Breki za Ceramic & Diski (Brembo)",
            partNumber = "04465-42190",
            category = PartCategory.BRAKES,
            brand = "Toyota",
            condition = PartCondition.NEW,
            priceTzs = 185000L,
            originalPriceTzs = 265000L,
            discountPercent = 30,
            rating = 4.9,
            reviewCount = 148,
            compatibleVehicles = listOf("Toyota Harrier 2020", "Toyota RAV4", "Lexus NX"),
            descriptionEn = "Low-dust high-friction ceramic brake pads paired with ventilated cross-drilled front discs for silent, fade-free stopping in city and highway driving.",
            descriptionSw = "Pedi halisi za breki zisizotoa vumbi wala kelele, zikiwa na diski zenye matundu ya kupooza joto kwa usalama wa hali ya juu mjini na safarini.",
            specs = mapOf(
                "OEM Reference" to "04465-42190",
                "Material" to "Carbon-Ceramic & High-Carbon Steel",
                "Axle Position" to "Front Left & Right",
                "Warranty" to "12 Months / 30,000 km",
                "Origin" to "Japan / Italy OEM Spec"
            ),
            imageResName = "brakes"
        ),
        SparePart(
            id = "oem_brake_02",
            nameEn = "BMW M-Sport Front Brake Caliper & Pad Set",
            nameSw = "Kalipa ya Breki & Pedi za BMW M-Sport (Mbele)",
            partNumber = "3411-6889-570",
            category = PartCategory.BRAKES,
            brand = "BMW",
            condition = PartCondition.NEW,
            priceTzs = 420000L,
            originalPriceTzs = 560000L,
            discountPercent = 25,
            rating = 4.9,
            reviewCount = 74,
            compatibleVehicles = listOf("BMW 330i G20", "BMW 320i", "BMW X3 G01"),
            descriptionEn = "Precision-engineered BMW G20 front brake kit delivering razor-sharp pedal response and superior thermal dissipation.",
            descriptionSw = "Mfumo imara wa breki za mbele kwa magari ya BMW G20 wenye uwezo mkubwa wa kupunguza joto na kusimamisha gari kwa haraka.",
            specs = mapOf(
                "OEM Reference" to "3411-6889-570",
                "Piston Count" to "4-Piston Fixed",
                "Rotor Diameter" to "348 mm Ventilated",
                "Warranty" to "12 Months OEM",
                "Origin" to "Germany"
            ),
            imageResName = "brakes"
        ),
        SparePart(
            id = "oem_oil_01",
            nameEn = "Castrol EDGE 5W-30 Full Synthetic + OEM Filter Kit",
            nameSw = "Oili ya Synthetic 5W-30 + Chujio la Oili (OEM Kit)",
            partNumber = "90915-YZZD2",
            category = PartCategory.OIL,
            brand = "Toyota",
            condition = PartCondition.NEW,
            priceTzs = 115000L,
            originalPriceTzs = 145000L,
            discountPercent = 20,
            rating = 4.8,
            reviewCount = 312,
            compatibleVehicles = listOf("Toyota Harrier 2020", "Toyota Land Cruiser Prado", "Nissan X-Trail T32", "Universal"),
            descriptionEn = "5-Liter Titanium FST full synthetic 5W-30 engine oil bundled with genuine Japanese spin-on oil filter and crush washer.",
            descriptionSw = "Oili safi ya lita 5 aina ya 5W-30 Full Synthetic ikiambatana na chujio halisi la oili kwa ulinzi wa juu wa injini.",
            specs = mapOf(
                "Viscosity" to "SAE 5W-30 API SP / ILSAC GF-6",
                "Volume" to "5 Liters + Filter",
                "Drain Interval" to "10,000 km",
                "Part No." to "90915-YZZD2"
            ),
            imageResName = "engine"
        ),
        SparePart(
            id = "oem_engine_01",
            nameEn = "Denso Iridium TT Spark Plugs (Set of 4)",
            nameSw = "Plagi za Denso Iridium TT (Seti ya 4)",
            partNumber = "IK20TT-4702",
            category = PartCategory.ENGINE,
            brand = "Nissan",
            condition = PartCondition.NEW,
            priceTzs = 96000L,
            originalPriceTzs = 120000L,
            discountPercent = 20,
            rating = 4.9,
            reviewCount = 205,
            compatibleVehicles = listOf("Nissan X-Trail T32", "Toyota Harrier 2020", "Honda CR-V 2019"),
            descriptionEn = "Twin-tip laser-welded Iridium spark plugs engineered for faster cold starts, smoother idling, and up to 8% better fuel economy.",
            descriptionSw = "Plagi za kisasa za Iridium zinazowasha injini haraka, kupunguza matumizi ya mafuta na kuongeza nguvu ya gari.",
            specs = mapOf(
                "Electrode" to "0.4 mm Iridium / 0.7 mm Platinum",
                "Thread Size" to "14 mm x 19 mm",
                "Service Life" to "100,000 km",
                "Origin" to "Denso Japan"
            ),
            imageResName = "engine"
        ),
        SparePart(
            id = "oem_elec_01",
            nameEn = "Matrix LED Adaptive Headlight Assembly (Pair)",
            nameSw = "Taa ya Mbele ya Matrix LED (Seti ya Kulia & Kushoto)",
            partNumber = "8W0-941-033C",
            category = PartCategory.ELECTRICAL,
            brand = "Audi",
            condition = PartCondition.NEW,
            priceTzs = 890000L,
            originalPriceTzs = 1150000L,
            discountPercent = 22,
            rating = 4.8,
            reviewCount = 39,
            compatibleVehicles = listOf("Audi Q5 Quattro", "Audi A4", "BMW 330i G20"),
            descriptionEn = "Ultra-bright 6000K crystal projector LED headlight module with dynamic daytime running light signature and plug-and-play CANBUS harness.",
            descriptionSw = "Taa za kisasa za LED zenye mwanga mkali wa usiku (6000K) na mfumo wa Daytime Running Light unaochomekwa moja kwa moja.",
            specs = mapOf(
                "Color Temp" to "6000K Pure Daylight",
                "Voltage" to "12V CANBUS Error-Free",
                "Waterproof" to "IP67 Sealed",
                "Warranty" to "18 Months"
            ),
            imageResName = "wheels"
        ),
        SparePart(
            id = "oem_tire_01",
            nameEn = "Michelin Pilot Sport 4S SUV Tire (235/55 R19)",
            nameSw = "Tairi la Michelin Pilot Sport 4S (235/55 R19)",
            partNumber = "MICH-23555R19",
            category = PartCategory.TIRES,
            brand = "Mercedes-Benz",
            condition = PartCondition.NEW,
            priceTzs = 340000L,
            originalPriceTzs = 400000L,
            discountPercent = 15,
            rating = 4.9,
            reviewCount = 91,
            compatibleVehicles = listOf("Mercedes-Benz C200 / Actros", "Toyota Harrier 2020", "Honda CR-V 2019", "Audi Q5 Quattro"),
            descriptionEn = "High-grip radial performance tire featuring bi-compound tread technology for wet-road confidence and quiet cabin comfort.",
            descriptionSw = "Tairi imara la kiwango cha kimataifa lenye mshiko mkubwa kwenye lami kavu na mvua bila kelele ndani ya gari.",
            specs = mapOf(
                "Size" to "235/55 R19 105Y XL",
                "Treadwear" to "300 AA A",
                "Speed Rating" to "Y (300 km/h)",
                "Manufacturing" to "2025/2026 Fresh Batch"
            ),
            imageResName = "wheels"
        ),
        SparePart(
            id = "oem_body_01",
            nameEn = "Ford Ranger Wildtrak Matte Black Grille & Bumper Trim",
            nameSw = "Grili ya Mbele & Bampa ya Ford Ranger Wildtrak",
            partNumber = "FR-WT-2023-GRL",
            category = PartCategory.BODY,
            brand = "Ford",
            condition = PartCondition.NEW,
            priceTzs = 295000L,
            originalPriceTzs = 350000L,
            discountPercent = 16,
            rating = 4.7,
            reviewCount = 28,
            compatibleVehicles = listOf("Ford Ranger Wildtrak", "Ford Everest"),
            descriptionEn = "Heavy-duty UV-resistant ABS honeycomb front grille with integrated amber marker LEDs and OEM mounting clips.",
            descriptionSw = "Grili ya mbele ya kisasa isiyofifia kwa jua, ikiwa na taa ndogo za urembo na klipu halisi za kufunga.",
            specs = mapOf(
                "Material" to "Automotive-Grade ABS",
                "Finish" to "Satin Obsidian Black",
                "Fitment" to "Direct Bolt-On OEM Clips"
            ),
            imageResName = "wheels",
            stockCount = 0,
            supplierId = "sup_ilala_euro",
            supplierName = "Ilala Direct Auto Imports"
        ),
        SparePart(
            id = "oem_engine_02",
            nameEn = "Hyundai / Kia Genuine Timing Chain & Tensioner Kit",
            nameSw = "Seti ya Mnyororo wa Timing & Tensioner (Hyundai)",
            partNumber = "24321-2E200",
            category = PartCategory.ENGINE,
            brand = "Hyundai",
            condition = PartCondition.NEW,
            priceTzs = 245000L,
            originalPriceTzs = null,
            discountPercent = 0,
            rating = 4.8,
            reviewCount = 56,
            compatibleVehicles = listOf("Hyundai Tucson 2021", "Hyundai Elantra", "Kia Sportage"),
            descriptionEn = "Complete Mobis OEM timing chain assembly including hydraulic tensioner, guide rails, and cam sprockets.",
            descriptionSw = "Seti kamili ya mnyororo wa timing wa kiwandani pamoja na tensioner na miongozo yake kwa utendaji thabiti wa injini.",
            specs = mapOf(
                "OEM Code" to "24321-2E200",
                "Engine Fit" to "2.0L / 2.4L GDI & MPI",
                "Brand" to "Hyundai Mobis Genuine"
            ),
            imageResName = "engine"
        ),
        SparePart(
            id = "oem_elec_02",
            nameEn = "Honda CR-V Alternator 130A (Refurbished Grade-A)",
            nameSw = "Alteneta ya Honda CR-V 130A (Used Safi Japan)",
            partNumber = "31100-5PA-A01",
            category = PartCategory.ELECTRICAL,
            brand = "Honda",
            condition = PartCondition.USED,
            priceTzs = 210000L,
            originalPriceTzs = 280000L,
            discountPercent = 25,
            rating = 4.6,
            reviewCount = 31,
            compatibleVehicles = listOf("Honda CR-V 2019", "Honda Civic", "Honda Accord"),
            descriptionEn = "Bench-tested Japan import OEM alternator with fresh bearings and voltage regulator, guaranteed output 14.2V under load.",
            descriptionSw = "Alteneta halisi kutoka Japan iliyokaguliwa na kufungwa bearing mpya, inazalisha umeme thabiti wa 14.2V.",
            specs = mapOf(
                "Output" to "12V / 130 Amps",
                "Pulley" to "7-Groove Clutch Pulley",
                "Testing" to "Passed 100% Load Bench Test"
            ),
            imageResName = "engine"
        ),
        SparePart(
            id = "oem_brake_03",
            nameEn = "Land Cruiser Prado Rear Brake Shoe & Rotor Set",
            nameSw = "Seti ya Breki za Nyuma Toyota Prado TX/VX",
            partNumber = "42431-60311",
            category = PartCategory.BRAKES,
            brand = "Toyota",
            condition = PartCondition.NEW,
            priceTzs = 275000L,
            originalPriceTzs = 390000L,
            discountPercent = 30,
            rating = 4.9,
            reviewCount = 119,
            compatibleVehicles = listOf("Toyota Land Cruiser Prado", "Toyota Hilux", "Toyota Fortuner"),
            descriptionEn = "Heavy-duty off-road spec rear ventilated brake discs and pads built for rugged Tanzanian terrain and heavy towing.",
            descriptionSw = "Diski na pedi ngumu za breki za nyuma kwa Prado na Hilux zinazohimili barabara ngumu na mizigo mizito.",
            specs = mapOf(
                "OEM Code" to "42431-60311",
                "Disc Thickness" to "18 mm Heavy Duty",
                "Fitment" to "Prado J150 / Hilux Revo"
            ),
            imageResName = "brakes"
        ),
        SparePart(
            id = "oem_scania_01",
            nameEn = "Scania R450 / P410 Heavy-Duty Oil & Fuel Filter Kit",
            nameSw = "Seti ya Chujio la Oili & Mafuta Scania R450 / P410",
            partNumber = "SCAN-2022275",
            category = PartCategory.OIL,
            brand = "Scania",
            condition = PartCondition.NEW,
            priceTzs = 165000L,
            originalPriceTzs = 210000L,
            discountPercent = 21,
            rating = 4.9,
            reviewCount = 67,
            compatibleVehicles = listOf("Scania R450 / P410 Truck", "Scania G460", "Scania Series 5/6"),
            descriptionEn = "Genuine heavy-duty commercial truck service filter kit engineered for long-haul East African highway routes.",
            descriptionSw = "Chujio halisi la lori kubwa la Scania kwa ulinzi thabiti wa injini kwenye safari ndefu na mizigo mizito.",
            specs = mapOf(
                "OEM Code" to "2022275 / 173171",
                "Application" to "Scania Euro 5/6 Commercial Trucks",
                "Interval" to "45,000 km Heavy Haul"
            ),
            imageResName = "engine"
        ),
        SparePart(
            id = "oem_howo_01",
            nameEn = "Sinotruk Howo 371 Clutch Pressure Plate & Disc Kit",
            nameSw = "Seti ya Klachi (Pressure Plate & Sahani) Howo 371",
            partNumber = "WG9725160510",
            category = PartCategory.ENGINE,
            brand = "Howo",
            condition = PartCondition.NEW,
            priceTzs = 580000L,
            originalPriceTzs = 720000L,
            discountPercent = 19,
            rating = 4.8,
            reviewCount = 84,
            compatibleVehicles = listOf("Howo Sinotruk 371 Dump Truck", "Howo A7", "Sinotruk Tipper"),
            descriptionEn = "430mm diaphragm spring clutch assembly built for heavy construction and tipper operations.",
            descriptionSw = "Mfumo imara wa klachi ya Howo 371 (430mm) unaohimili mizigo mizito ya ujenzi na barabara za mikoani.",
            specs = mapOf(
                "OEM Code" to "WG9725160510",
                "Diameter" to "430 mm Pull-Type",
                "Fitment" to "Howo 371 / A7 WD615"
            ),
            imageResName = "engine"
        ),
        SparePart(
            id = "oem_mitsubishi_01",
            nameEn = "Mitsubishi Fuso / Pajero Front Hub & Wheel Bearing Kit",
            nameSw = "Bearing ya Tairi la Mbele Mitsubishi Fuso / Pajero",
            partNumber = "MC837054-OEM",
            category = PartCategory.TIRES,
            brand = "Mitsubishi",
            condition = PartCondition.NEW,
            priceTzs = 135000L,
            originalPriceTzs = null,
            discountPercent = 0,
            rating = 4.8,
            reviewCount = 43,
            compatibleVehicles = listOf("Mitsubishi Fuso Canter / Pajero", "Mitsubishi L200 Triton"),
            descriptionEn = "High-load tapered roller bearing and oil seal kit manufactured in Japan for Fuso Canter & Pajero.",
            descriptionSw = "Bearing ngumu kutoka Japan kwa Mitsubishi Fuso Canter na Pajero isiyopata joto wala kelele.",
            specs = mapOf(
                "OEM Reference" to "MC837054",
                "Seal Type" to "Double-Lip Oil Seal Included"
            ),
            imageResName = "wheels"
        ),
        SparePart(
            id = "oem_mazda_subaru_01",
            nameEn = "Mazda CX-5 / Subaru Forester Brembo Brake Pad Set",
            nameSw = "Pedi za Breki Mazda CX-5 & Subaru Forester",
            partNumber = "KAY0-33-28Z",
            category = PartCategory.BRAKES,
            brand = "Mazda",
            condition = PartCondition.NEW,
            priceTzs = 145000L,
            originalPriceTzs = 180000L,
            discountPercent = 19,
            rating = 4.8,
            reviewCount = 62,
            compatibleVehicles = listOf("Mazda CX-5 / Demio", "Subaru Forester XT", "Subaru Outback"),
            descriptionEn = "Quiet ceramic formula brake pads delivering clean wheels and confident stopping power for Mazda & Subaru crossovers.",
            descriptionSw = "Pedi laini za breki zisizotoa mlio kwa Mazda CX-5, Demio, na Subaru Forester.",
            specs = mapOf(
                "OEM Reference" to "KAY0-33-28Z",
                "Vehicles" to "Mazda CX-5 / Subaru Forester"
            ),
            imageResName = "brakes"
        ),
        SparePart(
            id = "oem_tata_01",
            nameEn = "Tata Prima / Xenon Diesel Injector & Sensor Assembly",
            nameSw = "Injekta ya Dizeli & Sensa Tata Prima / Xenon",
            partNumber = "TATA-27860799",
            category = PartCategory.ELECTRICAL,
            brand = "Tata",
            condition = PartCondition.NEW,
            priceTzs = 395000L,
            originalPriceTzs = 470000L,
            discountPercent = 16,
            rating = 4.7,
            reviewCount = 29,
            compatibleVehicles = listOf("Tata Prima / Xenon", "Tata LPT 1618 Truck"),
            descriptionEn = "Common-rail electronic diesel injector engineered for optimal fuel atomization on Tata commercial trucks & pickups.",
            descriptionSw = "Injekta ya dizeli kwa magari ya biashara ya Tata Prima na Xenon inayoboresha nguvu na kuokoa mafuta.",
            specs = mapOf(
                "OEM Code" to "27860799",
                "System" to "Common-Rail Diesel 12V/24V"
            ),
            imageResName = "engine"
        ),
        SparePart(
            id = "oem_subaru_01",
            nameEn = "Subaru Forester XT / Impreza Timing Belt & Water Pump Kit",
            nameSw = "Seti ya Mkanda wa Timing & Pampu ya Maji Subaru Forester",
            partNumber = "SUB-13028AA240",
            category = PartCategory.ENGINE,
            brand = "Subaru",
            condition = PartCondition.NEW,
            priceTzs = 310000L,
            originalPriceTzs = 385000L,
            discountPercent = 19,
            rating = 4.9,
            reviewCount = 51,
            compatibleVehicles = listOf("Subaru Forester XT", "Subaru Impreza WRX", "Subaru Legacy"),
            descriptionEn = "Complete Japanese Boxer engine timing belt kit with tensioner, idler pulleys, and die-cast water pump.",
            descriptionSw = "Seti kamili ya mkanda wa timing, tensioner na pampu ya maji kwa injini za Subaru Boxer.",
            specs = mapOf(
                "OEM Code" to "13028AA240",
                "Engine" to "EJ20 / EJ25 Boxer"
            ),
            imageResName = "engine"
        )
    )

    val partnerShops: List<SpareShop> = listOf(
        SpareShop(
            id = "shop_kariakoo",
            name = "MeC Kariakoo Auto Hub",
            area = "Msimbazi & Uhuru St, Dar es Salaam",
            distanceKm = "1.2 km",
            rating = 4.9,
            specialtyEn = "Toyota, Nissan & Prado OEM Spares",
            specialtySw = "Vipuri Halisi vya Toyota, Nissan & Prado",
            phone = "+255610852319",
            whatsappDigits = "255610852319"
        ),
        SpareShop(
            id = "shop_ilala",
            name = "Ilala Euro & Performance Motors",
            area = "Nyerere Rd, Ilala, Dar es Salaam",
            distanceKm = "2.8 km",
            rating = 4.8,
            specialtyEn = "BMW, Mercedes, Audi & Brake Systems",
            specialtySw = "Vipuri vya BMW, Mercedes, Audi & Breki",
            phone = "+255754890112",
            whatsappDigits = "255754890112"
        ),
        SpareShop(
            id = "shop_sinza",
            name = "Sinza Express Japanese Spares",
            area = "Sam Nujoma Rd, Sinza, Dar es Salaam",
            distanceKm = "5.4 km",
            rating = 4.8,
            specialtyEn = "Engines, Oils, Filters & Electricals",
            specialtySw = "Injini, Oili, Chujio & Mifumo ya Umeme",
            phone = "+255655220334",
            whatsappDigits = "255655220334"
        ),
        SpareShop(
            id = "shop_arusha",
            name = "Arusha Safari 4x4 Spare Depot",
            area = "Sokoine Rd, Arusha",
            distanceKm = "Same-Day Bus Cargo",
            rating = 4.9,
            specialtyEn = "4x4 Suspension, Tires & Body Parts",
            specialtySw = "Matairi, Bodi & Vipuri vya Safari 4x4",
            phone = "+255784556700",
            whatsappDigits = "255784556700"
        )
    )

    val initialSuppliers: List<SupplierDoc> = listOf(
        SupplierDoc(
            id = "sup_asia_hq",
            createdByUid = "system",
            name = "Asia Auto OEM Hub (Japan/UAE)",
            phone = "+255610852319",
            area = "Msimbazi & Uhuru, Kariakoo",
            specialtyBrands = "Toyota, Nissan, Honda, Lexus",
            idDocumentType = "NIDA",
            idNumber = "19890415-14102-00011-24"
        ),
        SupplierDoc(
            id = "sup_ilala_euro",
            createdByUid = "system",
            name = "Ilala Direct Auto Imports",
            phone = "+255754890112",
            area = "Nyerere Rd, Ilala",
            specialtyBrands = "BMW, Mercedes, Audi, Ford",
            idDocumentType = "NIDA",
            idNumber = "19910722-14105-00088-19"
        ),
        SupplierDoc(
            id = "sup_sinza_korea",
            createdByUid = "system",
            name = "Sinza Mobis & Bosch Depot",
            phone = "+255655220334",
            area = "Sam Nujoma Rd, Sinza",
            specialtyBrands = "Hyundai, Kia, Bosch, Denso",
            idDocumentType = "VOTER_ID",
            idNumber = "T-2020-4419283"
        )
    )
}
