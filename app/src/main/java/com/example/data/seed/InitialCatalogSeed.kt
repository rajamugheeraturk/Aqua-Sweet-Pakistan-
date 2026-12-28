package com.example.data.seed

import com.example.data.model.AvailabilityStatus
import com.example.data.model.ProductCategory

data class SeedProduct(
    val docId: String,
    val sku: String,
    val name: String,
    val category: ProductCategory,
    val subCategory: String,
    val description: String,
    val capacity: String = "",
    val unit: String = "Unit",
    val quoteOnly: Boolean = false
)

/**
 * Distinct initial catalog covering every product family specified by Aqua Sweet Pakistan.
 * No market prices or unverified specs are invented: items start as Admin Review Required
 * until verified purchase prices are entered and approved by the Admin.
 */
object InitialCatalogSeed {
    val products: List<SeedProduct> = listOf(
        // --- DOMESTIC RO SYSTEMS (13) ---
        SeedProduct("dom_5_stage", "ASP-DOM-005", "5 Stage Domestic RO System", ProductCategory.DOMESTIC_RO, "Multi-Stage RO", "Five-stage household reverse osmosis purifier with sediment, carbon, RO membrane, and post-carbon polishing.", "Domestic Home", "Set"),
        SeedProduct("dom_6_stage", "ASP-DOM-006", "6 Stage Domestic RO System", ProductCategory.DOMESTIC_RO, "Multi-Stage RO", "Six-stage domestic RO system adding mineral enhancement stage after reverse osmosis filtration.", "Domestic Home", "Set"),
        SeedProduct("dom_7_stage", "ASP-DOM-007", "7 Stage Domestic RO System", ProductCategory.DOMESTIC_RO, "Multi-Stage RO", "Seven-stage household RO unit with extended polishing and balanced mineral conditioning.", "Domestic Home", "Set"),
        SeedProduct("dom_8_stage", "ASP-DOM-008", "8 Stage Domestic RO System", ProductCategory.DOMESTIC_RO, "Multi-Stage RO", "Eight-stage under-sink RO system supporting optional alkaline and UV conditioning stages.", "Domestic Home", "Set"),
        SeedProduct("dom_9_stage", "ASP-DOM-009", "9 Stage Domestic RO System", ProductCategory.DOMESTIC_RO, "Multi-Stage RO", "Nine-stage comprehensive domestic RO purification configuration.", "Domestic Home", "Set"),
        SeedProduct("dom_alkaline", "ASP-DOM-ALK", "Alkaline RO Water Purifier", ProductCategory.DOMESTIC_RO, "Specialty RO", "Domestic reverse osmosis unit equipped with an alkaline post-treatment cartridge.", "Domestic Home", "Set"),
        SeedProduct("dom_mineral", "ASP-DOM-MIN", "Mineral RO Water Purifier", ProductCategory.DOMESTIC_RO, "Specialty RO", "Household RO purifier designed to add back essential minerals post-filtration.", "Domestic Home", "Set"),
        SeedProduct("dom_uv", "ASP-DOM-UV", "UV RO Water Purifier", ProductCategory.DOMESTIC_RO, "Specialty RO", "Domestic reverse osmosis system paired with a UV disinfection stage.", "Domestic Home", "Set"),
        SeedProduct("dom_uf", "ASP-DOM-UF", "UF Water Purifier", ProductCategory.DOMESTIC_RO, "Non-RO Purifiers", "Ultrafiltration purifier for municipal and low-TDS drinking water supplies.", "Domestic Home", "Set"),
        SeedProduct("dom_wall_mounted", "ASP-DOM-WM", "Wall Mounted RO System", ProductCategory.DOMESTIC_RO, "Cabinet RO", "Compact enclosed wall-mounted RO purifier for kitchen installation.", "Domestic Home", "Set"),
        SeedProduct("dom_stand_gauge", "ASP-DOM-SG", "Stand & Gauge Domestic RO", ProductCategory.DOMESTIC_RO, "Frame RO", "Open-frame domestic RO system fitted with mounting stand and pressure gauge.", "Domestic Home", "Set"),
        SeedProduct("dom_tankless", "ASP-DOM-TL", "Tankless Domestic RO System", ProductCategory.DOMESTIC_RO, "Direct Flow", "Space-saving direct-flow tankless reverse osmosis purifier.", "Direct Flow", "Set"),
        SeedProduct("dom_complete_kit", "ASP-DOM-KIT", "Complete Domestic RO Kit", ProductCategory.DOMESTIC_RO, "Kits", "Complete installation kit with housings, fittings, faucet, tubing, and tank options.", "Domestic Home", "Kit"),

        // --- COMMERCIAL RO PLANTS (10) ---
        SeedProduct("com_100_lph", "ASP-COM-100", "100 LPH Commercial RO Plant", ProductCategory.COMMERCIAL_RO, "Standard Capacity", "Compact commercial RO unit suitable for offices, clinics, and small cafes.", "100 LPH", "Plant", true),
        SeedProduct("com_250_lph", "ASP-COM-250", "250 LPH Commercial RO Plant", ProductCategory.COMMERCIAL_RO, "Standard Capacity", "Commercial reverse osmosis plant for restaurants, schools, and mid-size offices.", "250 LPH", "Plant", true),
        SeedProduct("com_500_lph", "ASP-COM-500", "500 LPH Commercial RO Plant", ProductCategory.COMMERCIAL_RO, "Standard Capacity", "Skid-mounted commercial RO system for hotels, commercial kitchens, and campuses.", "500 LPH", "Plant", true),
        SeedProduct("com_750_lph", "ASP-COM-750", "750 LPH Commercial RO Plant", ProductCategory.COMMERCIAL_RO, "Standard Capacity", "Medium-output commercial RO system with pretreatment vessel manifold.", "750 LPH", "Plant", true),
        SeedProduct("com_1000_lph", "ASP-COM-1000", "1000 LPH Commercial RO Plant", ProductCategory.COMMERCIAL_RO, "High Output", "Heavy-duty commercial RO plant suited for hospitals, water shops, and large institutions.", "1000 LPH", "Plant", true),
        SeedProduct("com_1500_lph", "ASP-COM-1500", "1500 LPH Commercial RO Plant", ProductCategory.COMMERCIAL_RO, "High Output", "Commercial plant configured with pressure vessels, gauges, and control panel.", "1500 LPH", "Plant", true),
        SeedProduct("com_2000_lph", "ASP-COM-2000", "2000 LPH Commercial RO Plant", ProductCategory.COMMERCIAL_RO, "High Output", "High-capacity commercial RO plant for drinking water businesses and resorts.", "2000 LPH", "Plant", true),
        SeedProduct("com_3000_lph", "ASP-COM-3000", "3000 LPH Commercial RO Plant", ProductCategory.COMMERCIAL_RO, "Enterprise Commercial", "Large commercial skid system designed around raw water TDS analysis.", "3000 LPH", "Plant", true),
        SeedProduct("com_5000_lph", "ASP-COM-5000", "5000 LPH Commercial RO Plant", ProductCategory.COMMERCIAL_RO, "Enterprise Commercial", "High-volume commercial purification plant built to site specifications.", "5000 LPH", "Plant", true),
        SeedProduct("com_custom", "ASP-COM-CUST", "Customized Commercial RO Plant", ProductCategory.COMMERCIAL_RO, "Custom Engineering", "Tailored commercial RO plant quoted after reviewing feed water quality and daily demand.", "Custom", "Plant", true),

        // --- INDUSTRIAL RO PLANTS (8) ---
        SeedProduct("ind_1_tph", "ASP-IND-1T", "1 Ton/Hour Industrial RO Plant", ProductCategory.INDUSTRIAL_RO, "Industrial Skid", "1 TPH industrial reverse osmosis plant engineered for factories and process water.", "1 Ton/Hr", "Plant", true),
        SeedProduct("ind_2_tph", "ASP-IND-2T", "2 Ton/Hour Industrial RO Plant", ProductCategory.INDUSTRIAL_RO, "Industrial Skid", "2 TPH industrial RO unit with pretreatment filtration and high-pressure pumping.", "2 Ton/Hr", "Plant", true),
        SeedProduct("ind_3_tph", "ASP-IND-3T", "3 Ton/Hour Industrial RO Plant", ProductCategory.INDUSTRIAL_RO, "Industrial Skid", "3 TPH industrial system featuring multi-vessel membrane arrays and PLC/panel control.", "3 Ton/Hr", "Plant", true),
        SeedProduct("ind_5_tph", "ASP-IND-5T", "5 Ton/Hour Industrial RO Plant", ProductCategory.INDUSTRIAL_RO, "Heavy Industry", "5 TPH heavy industrial RO plant configured for continuous production duty.", "5 Ton/Hr", "Plant", true),
        SeedProduct("ind_10_tph", "ASP-IND-10T", "10 Ton/Hour Industrial RO Plant", ProductCategory.INDUSTRIAL_RO, "Heavy Industry", "10 TPH high-output industrial water treatment system quoted per water lab report.", "10 Ton/Hr", "Plant", true),
        SeedProduct("ind_20_tph", "ASP-IND-20T", "20 Ton/Hour Industrial RO Plant", ProductCategory.INDUSTRIAL_RO, "Heavy Industry", "20 TPH turnkey industrial reverse osmosis plant with full pretreatment.", "20 Ton/Hr", "Plant", true),
        SeedProduct("ind_custom", "ASP-IND-CUST", "Customized Industrial RO Plant", ProductCategory.INDUSTRIAL_RO, "Custom Engineering", "Custom-engineered industrial RO system for boiler feed, beverage, and process lines.", "Custom", "Plant", true),
        SeedProduct("ind_container", "ASP-IND-CONT", "Containerized RO Plant", ProductCategory.INDUSTRIAL_RO, "Turnkey Mobile", "Factory-assembled containerized RO water plant ready for rapid site deployment.", "Custom", "Plant", true),

        // --- MEMBRANES (8) ---
        SeedProduct("mem_50_gpd", "ASP-MEM-050", "50 GPD RO Membrane", ProductCategory.MEMBRANES, "Domestic Membranes", "Standard residential spiral-wound reverse osmosis membrane element.", "50 GPD", "Pcs"),
        SeedProduct("mem_75_gpd", "ASP-MEM-075", "75 GPD RO Membrane", ProductCategory.MEMBRANES, "Domestic Membranes", "Household RO membrane replacement element for 75 GPD systems.", "75 GPD", "Pcs"),
        SeedProduct("mem_100_gpd", "ASP-MEM-100", "100 GPD RO Membrane", ProductCategory.MEMBRANES, "Domestic Membranes", "Higher-flow domestic RO membrane element.", "100 GPD", "Pcs"),
        SeedProduct("mem_150_gpd", "ASP-MEM-150", "150 GPD RO Membrane", ProductCategory.MEMBRANES, "Light Commercial", "Light commercial RO membrane element for compact dispensers.", "150 GPD", "Pcs"),
        SeedProduct("mem_200_gpd", "ASP-MEM-200", "200 GPD RO Membrane", ProductCategory.MEMBRANES, "Light Commercial", "200 GPD RO membrane for small commercial purifiers.", "200 GPD", "Pcs"),
        SeedProduct("mem_300_gpd", "ASP-MEM-300", "300 GPD RO Membrane", ProductCategory.MEMBRANES, "Light Commercial", "300 GPD reverse osmosis membrane element for office and cafe systems.", "300 GPD", "Pcs"),
        SeedProduct("mem_4040", "ASP-MEM-4040", "4040 Commercial RO Membrane", ProductCategory.MEMBRANES, "Commercial & Industrial", "4-inch x 40-inch spiral-wound membrane element for commercial RO plants.", "4040", "Pcs"),
        SeedProduct("mem_8040", "ASP-MEM-8040", "8040 Industrial RO Membrane", ProductCategory.MEMBRANES, "Commercial & Industrial", "8-inch x 40-inch high-capacity membrane element for industrial RO skids.", "8040", "Pcs"),

        // --- FILTERS & CARTRIDGES (14) ---
        SeedProduct("flt_pp_sediment", "ASP-FLT-PP", "PP Sediment Filter Cartridge", ProductCategory.FILTERS, "Pre-Filters", "Spun polypropylene sediment cartridge to capture sand, silt, and suspended particles.", "10\" / 20\"", "Pcs"),
        SeedProduct("flt_gac", "ASP-FLT-GAC", "GAC Carbon Filter Cartridge", ProductCategory.FILTERS, "Carbon Filters", "Granular activated carbon filter for taste, odor, and chlorine reduction.", "10\" / 20\"", "Pcs"),
        SeedProduct("flt_cto", "ASP-FLT-CTO", "CTO Carbon Block Filter", ProductCategory.FILTERS, "Carbon Filters", "Compressed carbon block cartridge for fine chlorine and organic adsorption.", "10\" / 20\"", "Pcs"),
        SeedProduct("flt_udf", "ASP-FLT-UDF", "UDF Carbon Filter Cartridge", ProductCategory.FILTERS, "Carbon Filters", "Universal dual-stage carbon cartridge for pre-RO filtration.", "10\"", "Pcs"),
        SeedProduct("flt_inline", "ASP-FLT-INL", "Inline Filter Cartridge", ProductCategory.FILTERS, "Inline Filters", "Sealed inline replacement cartridge for compact RO units.", "Inline", "Pcs"),
        SeedProduct("flt_post_carbon", "ASP-FLT-POST", "Post Carbon Polishing Filter", ProductCategory.FILTERS, "Post-Filters", "Final-stage inline activated carbon polishing cartridge.", "Inline", "Pcs"),
        SeedProduct("flt_mineral", "ASP-FLT-MIN", "Mineral Filter Cartridge", ProductCategory.FILTERS, "Specialty Cartridges", "Mineral conditioning cartridge used in multi-stage drinking water systems.", "Inline", "Pcs"),
        SeedProduct("flt_alkaline", "ASP-FLT-ALK", "Alkaline Filter Cartridge", ProductCategory.FILTERS, "Specialty Cartridges", "Alkaline post-treatment cartridge for pH conditioning.", "Inline", "Pcs"),
        SeedProduct("flt_uv_filter", "ASP-FLT-UV", "UV Filter Assembly", ProductCategory.FILTERS, "Microbial", "Compact ultraviolet disinfection lamp and chamber for purifiers.", "Domestic", "Set"),
        SeedProduct("flt_uf_filter", "ASP-FLT-UF", "UF Hollow Fiber Filter", ProductCategory.FILTERS, "Microbial", "Ultrafiltration membrane cartridge for non-RO drinking water setups.", "Inline", "Pcs"),
        SeedProduct("flt_big_blue", "ASP-FLT-BB", "Big Blue Filter Cartridge", ProductCategory.FILTERS, "Jumbo Cartridges", "Large-diameter jumbo cartridge for whole-house and commercial pre-filtration.", "Big Blue", "Pcs"),
        SeedProduct("flt_string_wound", "ASP-FLT-SW", "String Wound Filter Cartridge", ProductCategory.FILTERS, "Industrial Cartridges", "Wound depth sediment cartridge for silt-heavy raw water applications.", "10\" / 20\"", "Pcs"),
        SeedProduct("flt_pleated", "ASP-FLT-PLT", "Pleated Filter Cartridge", ProductCategory.FILTERS, "Industrial Cartridges", "Washable high-surface-area pleated sediment cartridge.", "10\" / 20\"", "Pcs"),
        SeedProduct("flt_industrial", "ASP-FLT-IND", "Industrial Cartridge Filter", ProductCategory.FILTERS, "Industrial Cartridges", "Heavy-duty cartridge element for industrial pre-RO housings.", "Industrial", "Pcs"),

        // --- PUMPS & MOTORS (6) ---
        SeedProduct("pmp_dom_booster", "ASP-PMP-DOM", "Domestic RO Booster Pump", ProductCategory.PUMPS, "Domestic Pumps", "Compact booster pump designed for domestic RO membrane feed pressure.", "50–100 GPD", "Pcs"),
        SeedProduct("pmp_75_gpd", "ASP-PMP-075", "75 GPD RO Booster Pump", ProductCategory.PUMPS, "Domestic Pumps", "Dedicated replacement booster pump for 75 GPD household systems.", "75 GPD", "Pcs"),
        SeedProduct("pmp_100_gpd", "ASP-PMP-100", "100 GPD RO Booster Pump", ProductCategory.PUMPS, "Domestic Pumps", "Booster pump suited for 100 GPD domestic and light commercial units.", "100 GPD", "Pcs"),
        SeedProduct("pmp_commercial", "ASP-PMP-COM", "Commercial RO Feed Pump", ProductCategory.PUMPS, "Commercial Pumps", "Heavy-duty commercial RO pump engineered for 100–5000 LPH plants.", "Commercial", "Pcs"),
        SeedProduct("pmp_vertical_multi", "ASP-PMP-VMS", "Vertical Multistage High-Pressure Pump", ProductCategory.PUMPS, "Industrial Pumps", "Stainless vertical multistage pump for commercial and industrial RO skids.", "High Pressure", "Pcs"),
        SeedProduct("pmp_motor", "ASP-PMP-MTR", "RO Plant Electric Motor", ProductCategory.PUMPS, "Motors", "Replacement industrial electric motor for feed and high-pressure pumps.", "Various HP", "Pcs"),

        // --- TANKS & PRESSURE VESSELS (10) ---
        SeedProduct("tnk_3_2g", "ASP-TNK-32G", "3.2 Gallon RO Storage Tank", ProductCategory.TANKS_VESSELS, "Domestic Tanks", "Pressurized drinking water storage tank for household RO systems.", "3.2 Gallon", "Pcs"),
        SeedProduct("tnk_4g", "ASP-TNK-4G", "4 Gallon RO Storage Tank", ProductCategory.TANKS_VESSELS, "Domestic Tanks", "Standard 4-gallon domestic reverse osmosis storage tank.", "4 Gallon", "Pcs"),
        SeedProduct("tnk_11g", "ASP-TNK-11G", "11 Gallon Storage Tank", ProductCategory.TANKS_VESSELS, "Commercial Tanks", "Higher-volume pressurized tank for offices and dispensers.", "11 Gallon", "Pcs"),
        SeedProduct("tnk_frp_vessel", "ASP-VSL-FRP", "FRP Pretreatment Vessel", ProductCategory.TANKS_VESSELS, "Vessels", "Corrosion-resistant fiberglass reinforced vessel for sand, carbon, or softener media.", "Multiple Sizes", "Pcs"),
        SeedProduct("tnk_pv_4040", "ASP-PV-4040", "4040 Pressure Vessel", ProductCategory.TANKS_VESSELS, "Membrane Vessels", "Pressure vessel housing for 4040 commercial RO membrane elements.", "4040", "Pcs"),
        SeedProduct("tnk_pv_8040", "ASP-PV-8040", "8040 Pressure Vessel", ProductCategory.TANKS_VESSELS, "Membrane Vessels", "High-pressure vessel housing for 8040 industrial RO membrane elements.", "8040", "Pcs"),
        SeedProduct("tnk_500l", "ASP-TNK-500L", "500L Water Storage Tank", ProductCategory.TANKS_VESSELS, "Bulk Tanks", "500-liter raw or purified water storage tank.", "500 L", "Pcs"),
        SeedProduct("tnk_1000l", "ASP-TNK-1000L", "1000L Water Storage Tank", ProductCategory.TANKS_VESSELS, "Bulk Tanks", "1000-liter storage tank for commercial RO installations.", "1000 L", "Pcs"),
        SeedProduct("tnk_2000l", "ASP-TNK-2000L", "2000L Water Storage Tank", ProductCategory.TANKS_VESSELS, "Bulk Tanks", "2000-liter commercial water buffer tank.", "2000 L", "Pcs"),
        SeedProduct("tnk_5000l", "ASP-TNK-5000L", "5000L / 10000L Storage Tank", ProductCategory.TANKS_VESSELS, "Bulk Tanks", "Large-capacity industrial storage tanks available on order or quote.", "5000–10000 L", "Pcs", true),

        // --- FITTINGS, VALVES & METERS (11) ---
        SeedProduct("fit_unions_elbows", "ASP-FIT-UEC", "RO Unions, Elbows & Tees Set", ProductCategory.FITTINGS, "Connectors", "Quick-connect RO fittings including straight unions, elbows, and tees.", "1/4\" / 3/8\"", "Pcs"),
        SeedProduct("fit_ball_valve", "ASP-FIT-BV", "RO Ball Valve", ProductCategory.FITTINGS, "Valves", "Shut-off ball valve for domestic tanks and commercial manifolds.", "Multiple", "Pcs"),
        SeedProduct("fit_check_valve", "ASP-FIT-CV", "Check Valve", ProductCategory.FITTINGS, "Valves", "One-way non-return check valve to prevent backflow.", "Multiple", "Pcs"),
        SeedProduct("fit_solenoid", "ASP-FIT-SV", "Solenoid Valve", ProductCategory.FITTINGS, "Valves", "Electrically actuated auto shut-off solenoid valve.", "24V / 220V", "Pcs"),
        SeedProduct("fit_flow_meter", "ASP-FIT-FM", "Rotameter / Flow Meter", ProductCategory.FITTINGS, "Meters", "Panel-mounted permeate and reject water flow meter.", "Multiple Ranges", "Pcs"),
        SeedProduct("fit_tds_meter", "ASP-FIT-TDS", "Digital TDS Meter", ProductCategory.FITTINGS, "Meters", "Handheld or inline total dissolved solids testing meter.", "ppm", "Pcs"),
        SeedProduct("fit_pressure_gauge", "ASP-FIT-PG", "Glycerine Pressure Gauge", ProductCategory.FITTINGS, "Meters", "Stainless-case analog pressure gauge for RO vessels and pumps.", "PSI / Bar", "Pcs"),
        SeedProduct("fit_switches", "ASP-FIT-SW", "High/Low Pressure & Float Switches", ProductCategory.FITTINGS, "Electrical", "Pump protection pressure switches and tank-level float switches.", "Standard", "Pcs"),
        SeedProduct("fit_tubing", "ASP-FIT-TUB", "RO Food-Grade Tubing", ProductCategory.FITTINGS, "Tubing", "Flexible food-grade tubing for domestic and light commercial RO plumbing.", "1/4\" / 3/8\"", "Roll"),
        SeedProduct("fit_housings", "ASP-FIT-HSG", "Filter & Membrane Housings", ProductCategory.FITTINGS, "Housings", "Replacement pre-filter housings and domestic membrane housings.", "Standard", "Pcs"),
        SeedProduct("fit_control_panel", "ASP-FIT-PNL", "RO Electrical Control Panel", ProductCategory.FITTINGS, "Electrical", "Custom-wired control panel with gauges, switches, and protection relays.", "Custom", "Set", true),

        // --- WATER TREATMENT EQUIPMENT & MEDIA (10) ---
        SeedProduct("wtr_softener", "ASP-WTR-SFT", "Water Softener System", ProductCategory.WATER_TREATMENT, "Systems", "Ion-exchange water softening plant for hardness and scale reduction.", "Custom", "Set", true),
        SeedProduct("wtr_multimedia", "ASP-WTR-MMF", "Multimedia & Sand Filter", ProductCategory.WATER_TREATMENT, "Systems", "Pretreatment vessel system layered with graded filtration media.", "Custom", "Set", true),
        SeedProduct("wtr_carbon_sys", "ASP-WTR-ACF", "Activated Carbon Filtration Plant", ProductCategory.WATER_TREATMENT, "Systems", "Commercial activated carbon vessel system for odor and chlorine control.", "Custom", "Set", true),
        SeedProduct("wtr_iron_removal", "ASP-WTR-IRF", "Iron Removal Filter", ProductCategory.WATER_TREATMENT, "Systems", "Dedicated filtration setup targeting dissolved iron in groundwater.", "Custom", "Set", true),
        SeedProduct("wtr_activated_carbon", "ASP-WTR-GAC", "Activated Carbon Media", ProductCategory.WATER_TREATMENT, "Media", "Bulk granular activated carbon filter media.", "Bag", "Bag"),
        SeedProduct("wtr_quartz_silica", "ASP-WTR-QZS", "Quartz Sand, Silica Sand & Gravel", ProductCategory.WATER_TREATMENT, "Media", "Graded support gravel, quartz sand, and silica media for FRP vessels.", "Bag", "Bag"),
        SeedProduct("wtr_resin", "ASP-WTR-RSN", "Ion Exchange Resin", ProductCategory.WATER_TREATMENT, "Media", "Cation exchange resin media for water softener vessels.", "Bag", "Bag"),
        SeedProduct("wtr_antiscalant", "ASP-WTR-ASC", "RO Antiscalant Chemical", ProductCategory.WATER_TREATMENT, "Chemicals", "Scale-inhibiting dosing chemical to help protect RO membranes.", "Can", "Can"),
        SeedProduct("wtr_dosing_pump", "ASP-WTR-DOS", "Chemical Dosing Pump", ProductCategory.WATER_TREATMENT, "Equipment", "Adjustable metering pump for antiscalant or disinfection dosing.", "Unit", "Pcs"),
        SeedProduct("wtr_uv_ozone", "ASP-WTR-UVO", "UV Sterilizer & Ozone System", ProductCategory.WATER_TREATMENT, "Equipment", "Commercial ultraviolet sterilizers and ozone disinfection generators.", "Commercial", "Set", true)
    )
}
