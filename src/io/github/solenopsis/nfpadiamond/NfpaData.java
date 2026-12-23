package io.github.solenopsis.nfpadiamond;

/** NFPA 704 reference content. Ratings meanings per the NFPA 704 severity scale;
 *  examples are typical but ratings are always assigned by the manufacturer/facility. */
public final class NfpaData {
    private NfpaData() {}

    public static final String DISCLAIMER =
            "Reference/training aid only. NFPA 704 ratings are assigned by the chemical manufacturer or facility and may vary by context. Always consult the product label, its Safety Data Sheet (SDS), and official NFPA 704 documents.";

    public static class Info {
        public final String title;
        public final String meaning;
        public final String[] hazards;
        public final String[] aware;
        public final String[] proceed;
        public final String[] examples;
        public Info(String title, String meaning, String[] hazards, String[] aware,
                    String[] proceed, String[] examples) {
            this.title = title; this.meaning = meaning; this.hazards = hazards;
            this.aware = aware; this.proceed = proceed; this.examples = examples;
        }
    }

    public static class Special {
        public final String glyph;    // what is drawn in the white quadrant
        public final String name;
        public final boolean standard; // part of NFPA 704 (2001) vs. commonly-used extension
        public final String meaning;
        public final String[] hazards;
        public final String[] aware;
        public final String[] proceed;
        public final String[] examples;
        public Special(String glyph, String name, boolean standard, String meaning,
                       String[] hazards, String[] aware, String[] proceed) {
            this(glyph, name, standard, meaning, hazards, aware, proceed, null);
        }
        public Special(String glyph, String name, boolean standard, String meaning,
                       String[] hazards, String[] aware, String[] proceed, String singleExample) {
            this.glyph = glyph; this.name = name; this.standard = standard; this.meaning = meaning;
            this.hazards = hazards; this.aware = aware; this.proceed = proceed;
            this.examples = singleExample == null ? null : new String[]{ singleExample };
        }
    }

    // Quadrant constants (also used by DiamondView geometry)
    public static final int Q_HEALTH = 0;  // blue, left
    public static final int Q_FLAM   = 1;  // red, top
    public static final int Q_INST   = 2;  // yellow, right
    public static final int Q_SPECIAL= 3;  // white, bottom

    public static final String[] NUMERIC_LABELS = {
            "0 — Minimal / None", "1 — Slight", "2 — Moderate / Hazardous",
            "3 — Serious", "4 — Severe / Deadly"
    };

    public static final String[] QUAD_TITLES = {
            "HEALTH (Blue)", "FLAMMABILITY (Red)", "INSTABILITY (Yellow)", "SPECIAL (White)"
    };

    // ---------------- HEALTH (blue, left) ----------------
    public static final Info[] HEALTH = {
        new Info("Health 0 — Normal Material",
            "Under normal conditions or in a fire, this material offers no hazard beyond that of an ordinary combustible.",
            new String[]{"No unusual health hazard identified for short exposure."},
            new String[]{"Unknown or unlabeled material should still be treated cautiously.",
                         "Decomposition products in a fire may still be hazardous."},
            new String[]{"Handle with ordinary hygiene (wash hands, no eating/drinking in work area).",
                         "Confirm specifics on the product SDS before routine use."},
            new String[]{"Typical: water, inert materials."}),
        new Info("Health 1 — Slightly Hazardous",
            "Exposure could cause irritation, but only minor residual injury even without treatment.",
            new String[]{"May irritate skin, eyes, or respiratory tract."},
            new String[]{"Avoid eye contact and prolonged skin contact.",
                         "Vapors/mists may be irritating in poorly ventilated spaces."},
            new String[]{"For eyes: flush with water for at least 15 minutes; get medical attention if irritation persists.",
                         "For skin: wash with soap and water. Use gloves and safety glasses as a baseline."},
            new String[]{"Typical: low-toxicity materials such as glycerin."}),
        new Info("Health 2 — Hazardous",
            "Intense or continued exposure could cause temporary incapacitation or possible residual injury unless prompt medical attention is given.",
            new String[]{"Toxic or harmful by inhalation, skin contact, or ingestion.",
                         "May cause moderate irritation or tissue damage on contact."},
            new String[]{"Use chemical goggles and appropriate gloves; ventilation matters.",
                         "Breathing vapors, mists, or dusts is the most common exposure route."},
            new String[]{"Move the exposed person to fresh air; remove contaminated clothing.",
                         "Seek medical attention for any significant exposure.",
                         "Use respiratory protection where vapors/dusts cannot be controlled."},
            new String[]{"Typical: xylene, styrene."}),
        new Info("Health 3 — Serious Hazard",
            "Short exposure could cause serious temporary or residual injury even with prompt medical care. Materials may be highly toxic or corrosive.",
            new String[]{"Corrosive to skin, eyes, and respiratory tract.",
                         "Highly toxic by inhalation; may cause serious burns or systemic poisoning."},
            new String[]{"Any exposure can be serious — prevent contact entirely.",
                         "Vapors may accumulate at low level or in confined spaces."},
            new String[]{"Evacuate the area if the material is released; only trained personnel with proper PPE (often including respirators) should respond.",
                         "Use emergency shower/eyewash immediately for contact, then get medical help.",
                         "Do not enter vapor clouds or confined spaces without atmosphere testing."},
            new String[]{"Typical: chlorine, sulfuric acid."}),
        new Info("Health 4 — Deadly",
            "Very short exposure to this material — even a few breaths or a moment of skin contact, without treatment — could cause death or serious residual injury.",
            new String[]{"Deadly by inhalation, skin absorption, or ingestion.",
                         "May cause rapid unconsciousness with little or no warning."},
            new String[]{"NO skin contact, NO exposure without supplied-air/SCBA protection.",
                         "Some materials at this level give no warning odor before collapse."},
            new String[]{"Evacuate immediately and keep others out.",
                         "Only trained emergency responders wearing SCBA should enter.",
                         "Decontaminate exposed persons; call emergency services / poison control."},
            new String[]{"Typical: hydrogen cyanide, phosgene."}),
    };

    // ---------------- FLAMMABILITY (red, top) ----------------
    public static final Info[] FLAM = {
        new Info("Flammability 0 — Will Not Burn",
            "Materials that will not burn under typical fire conditions (not combustible).",
            new String[]{"No fire hazard from the material itself.",
                         "May still decompose or burst containers under prolonged fire heat."},
            new String[]{"A nonflammable material can still be an oxidizer or asphyxiant — check the white quadrant."},
            new String[]{"Standard fire-response practices apply to surrounding materials.",
                         "Cool containers exposed to fire to prevent pressure rupture."},
            new String[]{"Typical: water, sand."}),
        new Info("Flammability 1 — Must Be Preheated to Burn",
            "Must be considerably heated before ignition; flash point at or above 93.4 °C (200 °F).",
            new String[]{"Combustible when hot; sustained heat can bring it to ignition.",
                         "Hot material may ignite on contact with a cooler ignition source or hot surfaces."},
            new String[]{"Watch process temperatures, hot work, and line heaters.",
                         "Ignition may be delayed; burned material can reignite."},
            new String[]{"Keep away from sustained heat and open flame.",
                         "Fight fires involving hot oils carefully — never use a water jet on burning hot oil (foam or suitable agent)."},
            new String[]{"Typical: motor oil, cooking oils (heated)."}),
        new Info("Flammability 2 — Must Be Moderately Heated to Ignite",
            "Must be moderately heated before ignition; flash point below 93.4 °C (200 °F) and at or above 37.8 °C (100 °F).",
            new String[]{"Ignites if warmed to near its flash point.",
                         "Produces combustible vapors when heated."},
            new String[]{"Hot surfaces, sparks, and static discharge are realistic ignition sources.",
                         "Vapors may accumulate in drums, sumps, and low areas."},
            new String[]{"Control ignition sources; use bonding/grounding when transferring.",
                         "Extinguish with dry chemical, CO2, foam, or water fog as appropriate."},
            new String[]{"Typical: diesel fuel, kerosene."}),
        new Info("Flammability 3 — Ignites Under Almost All Ambient Conditions",
            "Can be ignited under nearly all ambient temperature conditions; flash point below 37.8 °C (100 °F).",
            new String[]{"Vapors ignite readily; flame may flash back to the source.",
                         "Vapor is invisible and can travel to a distant ignition source."},
            new String[]{"Vapors are often heavier than air and roll along floors/ground.",
                         "Empty containers retain vapors and are hazardous."},
            new String[]{"Eliminate ALL ignition sources; ensure ventilation before work.",
                         "Never fight with a straight water jet — use foam, dry chemical, or CO2.",
                         "Call the fire department early; vapors can reach ignition sources far away."},
            new String[]{"Typical: gasoline, acetone."}),
        new Info("Flammability 4 — Very Rapidly Vaporizes and Burns",
            "Will rapidly or completely vaporize at normal pressure/temperature, or readily disperse in air and burn: flash point below 22.8 °C (73 °F) and boiling point below 37.8 °C (100 °F) — includes most flammable gases.",
            new String[]{"Gas leaks can form explosive mixtures with air.",
                         "Extremely fast flame speed; flash fires and vapor-cloud explosions are possible."},
            new String[]{"Any leak is a potential ignition/explosion hazard.",
                         "Heavier-than-air gases (propane, butane) pool in low spots."},
            new String[]{"Shut off gas supply if it can be done safely; otherwise evacuate upwind.",
                         "Do not extinguish a burning gas flame unless the flow can be stopped — unburned gas can accumulate and explode.",
                         "Cool exposed cylinders/tanks with water from a safe distance."},
            new String[]{"Typical: propane, hydrogen."}),
    };

    // ---------------- INSTABILITY (yellow, right) ----------------
    public static final Info[] INST = {
        new Info("Instability 0 — Normally Stable",
            "Normally stable, even under fire-exposure conditions; not water-reactive.",
            new String[]{"No unusual reactivity hazard identified."},
            new String[]{"Check compatibility with other stored chemicals anyway."},
            new String[]{"Store per SDS guidance; segregation from incompatibles still applies."},
            new String[]{"Typical: nitrogen, argon."}),
        new Info("Instability 1 — Unstable if Heated",
            "Normally stable, but can become unstable at elevated temperatures and pressures, or may react with water with some release of energy (but not violently).",
            new String[]{"Decomposition or polymerization possible when heated.",
                         "Heat build-up in storage (drums, tanks) can start a runaway reaction."},
            new String[]{"Watch for bulging containers, unusual odor, or heat — signs of ongoing reaction.",
                         "Sunlight or warm storage rooms can be enough."},
            new String[]{"Store cool; avoid heating and contaminating (contamination can trigger decomposition).",
                         "If containers are heated by fire, cool them from a safe distance.",
                         "Never fight a runaway polymerization with water jets without SDS guidance."},
            new String[]{"Materials needing only mild heating to destabilize — check the SDS."}),
        new Info("Instability 2 — Violent Chemical Change Possible",
            "Undergoes violent chemical change at elevated temperatures and pressures; reacts violently with water; or may form potentially explosive mixtures with water.",
            new String[]{"Violent reaction with water or at elevated temperature/pressure.",
                         "May release flammable/toxic gases on decomposition."},
            new String[]{"Water application during firefighting may trigger reaction — this is the classic trap for water-reactives.",
                         "Pressure build-up can rupture closed containers."},
            new String[]{"Keep dry; store away from water sources, sprinkler risk assessed per SDS.",
                         "In fire, use the agent the SDS recommends; cool only if safe.",
                         "Evacuate if containers swell, vent, or hiss."},
            new String[]{"Typical: styrene (polymerizes); sodium is often placarded at this level with a water-reactive mark."}),
        new Info("Instability 3 — May Detonate with Shock or Heat",
            "Capable of detonation or explosive decomposition, but requires a strong initiating source: strong shock, heat, or confinement; may react explosively with water (after heating).",
            new String[]{"Explosive decomposition possible from shock, heat, or contamination.",
                         "May detonate if confined or contaminated."},
            new String[]{"Old or degraded material can become far MORE sensitive (e.g., peroxide-formers).",
                         "Never disturb crystals, residues, or aged containers of suspect material."},
            new String[]{"Do not move, open, or disturb suspect containers.",
                         "Isolate the area, evacuate, and call explosives/EOD-capable responders.",
                         "Response must be by trained personnel only."},
            new String[]{"Many organic peroxide formulations and pressurized unstable gases."}),
        new Info("Instability 4 — May Detonate at Normal Conditions",
            "Readily capable of detonation or explosive decomposition at normal temperature and pressure; can decompose explosively even without an initiator.",
            new String[]{"May detonate spontaneously or from minor shock, friction, or heat.",
                         "Extremely sensitive primary explosives live here."},
            new String[]{"Absolutely no handling, movement, or disturbance.",
                         "Both impact AND friction can initiate."},
            new String[]{"Evacuate a wide area immediately; establish an exclusion zone.",
                         "Notify emergency services — only bomb-disposal (EOD) personnel should approach.",
                         "Do NOT use radios/phones close by; follow responder instructions exactly."},
            new String[]{"Typical: TNT, nitroglycerin."}),
    };

    // ---------------- SPECIAL (white, bottom) ----------------
    public static final Special[] SPECIALS = {
        new Special("W", "Water Reactive", true,
            "Reacts violently or dangerously with water — usually shown as a W with a strike-through.",
            new String[]{"Contact with water, rain, humid air, or wet hands can trigger fire, heat, or toxic gas release.",
                         "May release flammable hydrogen or toxic/corrosive fumes on contact with water."},
            new String[]{"Standard sprinkler protection may be WRONG for this material.",
                         "Sweat or damp gloves can be enough for some water-reactives."},
            new String[]{"Never apply water — use only the extinguishing agent the SDS specifies (often dry sand or Class D agent).",
                         "Store in tightly sealed, dry locations away from water sources."},
            "Sodium & potassium metals, calcium carbide, hydrides, silanes"),
        new Special("OX", "Oxidizer", true,
            "Oxidizing material — releases oxygen or supports combustion, greatly intensifying fire.",
            new String[]{"Makes other materials burn faster and hotter; can ignite fuels on contact.",
                         "Oxidizers plus organics/oils can ignite spontaneously."},
            new String[]{"Never store oxidizers with fuels, solvents, paper, or oily rags.",
                         "Contact with combustible dusts can create explosive mixtures."},
            new String[]{"Keep fuels and organics far away; clean spills of oxidizer without adding combustible absorbents (use the SDS-recommended method).",
                         "In fire, expect greatly accelerated burning — cooling and isolation, standard agents per SDS."},
            "Ammonium nitrate, hydrogen peroxide, calcium hypochlorite (pool chlorine), nitrates"),
        new Special("SA", "Simple Asphyxiant Gas", true,
            "A gas that displaces oxygen in air (e.g., nitrogen, helium, argon, CO2 as simple asphyxiant).",
            new String[]{"No warning properties — oxygen deficiency is odorless and colorless.",
                         "Rapid collapse possible in confined or low-ventilation spaces."},
            new String[]{"A hissing leak in a small room can create a lethal atmosphere within minutes.",
                         "Heavier gases pool in pits; lighter gases accumulate at ceilings."},
            new String[]{"Never enter to rescue — use supplied air and retrieval equipment; call for trained rescue.",
                         "Ventilate and test the atmosphere (oxygen meter) before re-entry."},
            "Nitrogen, argon, helium, CO2 — any gas displacing oxygen"),
        new Special("ACID", "Strong Acid", false,
            "Facility-added marker (not in the 2001 standard): strong acid — corrosive, low pH.",
            new String[]{"Corrosive burns to skin and eyes; vapors damage the respiratory tract.",
                         "Reacts with bases, metals (hydrogen gas!), and many organics."},
            new String[]{"Mixing acids with bleach/cyanides releases deadly gases.",
                         "Acid + metal containers can generate flammable hydrogen."},
            new String[]{"Flush contacts with large amounts of water 15+ minutes; remove contaminated clothing.",
                         "Neutralize spills only with SDS-approved agents; segregate from bases."},
            "Sulfuric, hydrochloric, nitric acids; battery electrolyte"),
        new Special("ALK", "Strong Base (Alkali)", false,
            "Facility-added marker (not in the 2001 standard): strong alkali/base — corrosive, high pH.",
            new String[]{"Caustic burns, often deeper and less immediately painful than acid burns.",
                         "Dissolves proteins and saponifies fats — severe eye damage."},
            new String[]{"Damage may feel mild at first but worsens over minutes to hours.",
                         "Reacts with acids violently (heat + spatter)."},
            new String[]{"Flush with large amounts of water 15–60 minutes (alkalis need longer); emergency eyewash/shower.",
                         "Keep segregated from acids."},
            "Caustic soda (NaOH), potassium hydroxide, lime, drain cleaners"),
        new Special("COR", "Corrosive", false,
            "Facility-added marker (not in the 2001 standard): corrosive to skin, eyes, metals.",
            new String[]{"Destroys living tissue on contact; attacks metal containers and structures.",
                         "Vapors/mists irritate or burn airways."},
            new String[]{"Splash hazards during transfer are the most common exposure.",
                         "Corrosives can weaken racks and secondary containment over time."},
            new String[]{"Face shield + goggles + gloves + apron for handling.",
                         "Eyewash/shower within 10 seconds' reach; flush 15+ minutes on contact."},
            "Strong acids/bases, bleach, bromine, battery electrolyte"),
        new Special("HH", "Health Hazard (chronic)", false,
            "GHS-derived marker (not part of NFPA 704): chronic health hazard — carcinogenicity, respiratory sensitization, reproductive toxicity, etc.",
            new String[]{"Serious long-term effects: cancer, organ damage, fertility harm, sensitization.",
                         "Effects may appear after repeated low-level exposure — acute warning signs can be absent."},
            new String[]{"Chronic hazards hide — engineering controls and PPE matter even when nothing is felt.",
                         "Check exposure limits (OEL/TLV) and monitoring requirements."},
            new String[]{"Minimize exposure duration and concentration; use fume hoods/containment.",
                         "Report any suspected chronic-effect exposure; medical surveillance may apply."},
            "Pathogen cultures, biomedical waste, infectious sample shipments"),
        new Special("CW", "Chemical Weapon (user-added)", false,
            "User-added marker: chemical warfare agents or chemical munitions may be present.",
            new String[]{"Nerve, blister, blood, or choking agents — lethal in trace amounts.",
                         "Vapor inhalation and liquid skin contact both deadly; some agents penetrate clothing."},
            new String[]{"Do NOT enter without CBRN-level protection (SCBA + fully encapsulating suit).",
                         "Large downwind evacuation distances — move upwind/crosswind immediately.",
                         "Symptoms (pinpoint pupils, drooling, convulsions, blisters) indicate exposure."},
            new String[]{"Evacuate upwind and call emergency services / military EOD.",
                         "Entry only for CBRN-trained teams with detection equipment.",
                         "Decontaminate with soap/water or prescribed kits; specialized medical care (nerve-agent antidotes) may be required."},
            "Nerve agents (GB/Sarin, VX), blister agents (mustard), choking agents (chlorine, phosgene), blood agents (cyanide)"),
        new Special("☣", "Biological Hazard", false,
            "Facility-added marker (not in the 2001 standard): biological hazard (infectious agents, toxins).",
            new String[]{"Infection or toxic exposure via contact, splash, or aerosol.",
                         "Aerosols from spills or centrifuge failures are a key risk."},
            new String[]{"Standard + transmission-based precautions; biosafety cabinet for open work.",
                         "Sharps are the most common exposure route."},
            new String[]{"Follow institutional biosafety procedures; report exposures immediately for post-exposure prophylaxis.",
                         "Disinfect spills with approved agents; autoclave contaminated waste."},
            "Liquid nitrogen, liquid oxygen, LNG, dry ice"),
        new Special("CRY", "Cryogenic", false,
            "Facility-added marker (not in the 2001 standard): cryogenic material — extremely cold liquefied gas.",
            new String[]{"Frostbite and embrittlement on skin/eye contact in seconds.",
                         "Expanding to hundreds of times its liquid volume — asphyxiation and pressure-rupture hazards.",
                         "Cold traps condense oxygen from air, creating fire hazards."},
            new String[]{"Condensed oxygen on clothing/oil makes them violently flammable.",
                         "Never seal cryogenic liquids in a closed vessel without a pressure relief."},
            new String[]{"Loose-fitting insulated gloves, face shield, no cuffs/rings to trap liquid.",
                         "Warm tissue slowly with lukewarm water; never rub.",
                         "Ventilate; treat oxygen-deficiency like any asphyxiant."},
            "Pesticides, cyanide compounds, organophosphates, arsenic materials"),
        new Special("☠", "Poison / Acute Toxicity", false,
            "Facility-added marker (not in the 2001 standard): highly toxic / poison material.",
            new String[]{"Toxic by ingestion, inhalation, or skin contact in small quantities.",
                         "Delayed symptoms are possible — do not wait for symptoms to act."},
            new String[]{"Treat every unlabeled powder/liquid spill as potentially toxic.",
                         "Check the white quadrant for synergistic hazards (e.g., + OX, + water-reactives)."},
            new String[]{"Contact poison control immediately for any exposure; have the SDS ready.",
                         "Full PPE per SDS; isolate and decontaminate spills."},
            "Sealed isotope sources, industrial gauges, uranium/thorium materials"),
        new Special("☢", "Radioactive (facility-added)", false,
            "Facility-added marker (not part of NFPA 704): radioactive material present.",
            new String[]{"Ionizing radiation exposure; contamination spread risk.",
                         "NFPA 704 does not convey radiation dose rates — consult radiation safety signage."},
            new String[]{"Time, distance, shielding — in that order.",
                         "Only radiation-trained personnel should handle spills."},
            new String[]{"Evacuate per radiation safety officer (RSO) instructions; do not attempt cleanup without survey instruments.",
                         "Call the RSO / emergency line; prevent contamination spread (shoes, hands)."},
            "Dynamite, detonators/blasting caps, munitions, consumer fireworks"),
        new Special("EXP", "Explosive", false,
            "GHS-derived marker (not part of NFPA 704): explosive material — exploding-bomb glyph.",
            new String[]{"Mass explosion, projection, or fireball hazard from shock, friction, or heat.",
                         "Sensitivity may increase with age, contamination, or crystallization."},
            new String[]{"Keep away from ignition, impact, and friction; check storage quantity limits.",
                         "Suspect aged or swollen containers — never move them."},
            new String[]{"Evacuate and exclude; only EOD-trained responders should approach.",
                         "Follow site explosive-safety plan and licensed magazine storage rules."},
            "Propane & oxygen cylinders, compressed N2/argon, aerosol cans"),
        new Special("GAS", "Compressed Gas", false,
            "GHS-derived marker (not part of NFPA 704): gas under pressure — cylinder glyph.",
            new String[]{"Cylinders may rupture or become projectiles when heated or damaged.",
                         "Sudden release can cause cryogenic burns or oxygen displacement."},
            new String[]{"Leaking gas may be invisible, odorless, and accumulate in low or high spots.",
                         "Never reuse a cylinder for a different gas or over-fill it."},
            new String[]{"Move cylinders only with valve caps secured; store upright and chained.",
            		 "Cool fire-exposed cylinders from a distance; evacuate if hissing or venting."},
            "Low-hazard solvents, dilute cleaners, nuisance dusts & mists"),
        new Special("IRR", "Irritant / Harmful", false,
            "GHS-derived marker (not part of NFPA 704): irritant or harmful material — exclamation glyph.",
            new String[]{"May irritate skin, eyes, or airways; harmful if swallowed or inhaled.",
                         "May cause drowsiness, dizziness, or respiratory irritation."},
            new String[]{"Avoid mists/dusts; wear splash protection and work ventilated.",
                         "Check for synergistic effects with other handled chemicals."},
            new String[]{"Flush eyes/skin 15 minutes on contact; move to fresh air if irritated.",
                         "Review the SDS for PPE and first-aid specifics."},
            "Pesticides, heavy-metal compounds, aquatic-toxic solvents & wastes"),
        new Special("♻", "Environmental Hazard", false,
            "GHS-derived marker (not part of NFPA 704): aquatic/environmental toxicity — tree-and-fish glyph concept (shown as ♻).",
            new String[]{"Toxic to aquatic life with long-lasting effects.",
                         "Spills to drains, soil, or waterways can trigger reporting obligations."},
            new String[]{"Never wash spills to the storm drain — that is a reportable release.",
                         "Secondary containment is the primary defense."},
            new String[]{"Dam, absorb, and collect spills; use SDS-compatible cleanup materials.",
                         "Notify environmental/EHS per site rules; dispose as hazardous waste."},
            "Benzene, methylene chloride, formaldehyde, isocyanates"),
    };

    public static Info infoFor(int quadrant, int rating) {
        switch (quadrant) {
            case Q_HEALTH: return HEALTH[rating];
            case Q_FLAM:   return FLAM[rating];
            case Q_INST:   return INST[rating];
            default: return null;
        }
    }

    public static String shortNumeric(int rating) { return NUMERIC_LABELS[rating]; }
}
