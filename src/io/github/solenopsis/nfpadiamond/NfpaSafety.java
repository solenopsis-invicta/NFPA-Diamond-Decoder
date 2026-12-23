package io.github.solenopsis.nfpadiamond;

/** Step-by-step safety instructions per NFPA rating / special symbol. */
public final class NfpaSafety {

    public static String[] forNumeric(int quadrant, int rating) {
        switch (quadrant) {
            case 0: return HEALTH[rating];
            case 1: return FLAM[rating];
            case 2: return INST[rating];
            default: return null;
        }
    }

    private static final String[][] HEALTH = {
        {"Confirm the material identity on the label/SDS before use.", "Use ordinary hygiene: gloves for messy work, wash hands, no food or drink in the area.", "Store sealed and labeled, away from food, drink, and medicines.", "If identity is unknown, treat the material as at least Health 2 until checked."},
        {"Wear safety glasses and nitrile gloves as a baseline.", "Work with adequate ventilation; avoid breathing mists or dusts.", "On skin or eye contact: flush with water for at least 15 minutes.", "Read SDS first-aid (Section 4) before first use."},
        {"Before starting: locate the eyewash, safety shower, and spill kit.", "Use chemical goggles and compatible gloves; add respiratory protection if vapors/dusts are not controlled.", "Keep containers closed; work ventilated.", "On contact: flush 15–20 minutes, remove contaminated clothing, get medical advice.", "Report every exposure the same day."},
        {"Do not handle without a written procedure and supervisor approval.", "Full PPE: face shield + goggles, chemical-resistant gloves/suit, respirator per SDS.", "Keep eyewash/shower within 10 seconds' reach; do not work alone.", "On release: evacuate and alert others; contain only if trained and protected.", "Any contact is a medical emergency: flush immediately, then get medical help."},
        {"Area entry ONLY by trained responders wearing SCBA/supplied air.", "Establish an exclusion zone — no unprotected entry, ever.", "Pre-plan: decontamination corridor, buddy system, emergency contact posted.", "Exposure: remove person from area, decontaminate, call emergency services and poison control.", "Do not attempt spill cleanup — notify hazmat response."},
        };
    private static final String[][] FLAM = {
        {"Store away from heat anyway; protect containers from impact.", "Fight surrounding fires normally; cool containers exposed to fire heat.", "Check the white quadrant — nonflammable materials can still oxidize or asphyxiate."},
        {"Keep away from sustained heat; hot-work permit required nearby.", "Store below its flash point; ground heated transfer equipment.", "Fire: foam or dry chemical — never a water jet on burning hot oil.", "Cool fire-exposed containers from a distance."},
        {"No smoking, flames, or sparks; control static.", "Bond and ground containers during transfers; use non-sparking tools.", "Store below 38 °C where practical; keep lids closed.", "Spill: eliminate ignition sources first, then absorb.", "Fire: dry chemical, foam, or CO2."},
        {"Eliminate ALL ignition sources; no rated? use only rated electrical where vapors can reach.", "Ground and bond during pouring; ventilate at low level (vapors sink).", "Store in an approved flammables cabinet; keep workstation quantities minimal.", "Fire: expect flashback — attack with foam/dry chemical from a safe distance; call the fire department early.", "Beware re-ignition; evacuate if fire spreads."},
        {"Handle only with grounded/inerted equipment where possible.", "Check fittings with leak-detection fluid, never with flame.", "Store cylinders upright, capped, chained, in ventilated storage.", "Leak: shut off if safe; otherwise evacuate upwind and remove ignition sources remotely.", "Fire: do NOT extinguish burning gas unless flow can be stopped; cool cylinders from a distance."},
        };
    private static final String[][] INST = {
        {"Standard storage segregation still applies.", "Check a compatibility chart before mixing with anything new.", "Store sealed, labeled, and temperature-controlled."},
        {"Store cool, away from heat and sun; date containers when opened.", "Avoid contamination — traces can start decomposition.", "Watch for bulging drums, unusual odor, or warmth: evacuate and call EHS.", "Fire: cool containers from a safe distance."},
        {"Keep strictly dry if water-reactive; assess sprinkler risk per SDS.", "Use clean, dry, non-sparking tools; avoid contamination.", "Heat, gas evolution, or swelling = leave and call for help.", "Fire: use only the extinguishing agent the SDS names.", "Evacuate if containers swell, hiss, or vent."},
        {"Handle only under a written instability/explosive procedure.", "No impact, friction, or sparks; non-metallic tools only.", "Inspect age and condition — old material can become shock-sensitive.", "Suspect container: do NOT move or open; isolate, evacuate, call EOD-trained responders.", "Store minimal quantities with required barricading."},
        {"Do not handle, move, or disturb — call bomb disposal (EOD).", "Evacuate a wide area; set an exclusion zone per blast tables.", "No radios, phones, or transmitters near suspect material.", "Only trained personnel, remote handling only.", "Preserve the scene for responders."},
        };

    public static String[] forSpecial(String glyph) {
        if (glyph == null) return null;
        if (glyph.equals("W")) return new String[]{"Keep it absolutely dry: dry storage, dry tools, dry PPE.", "Never apply water or water-based extinguishers; use dry sand or Class D agent per SDS.", "Store away from sprinklers, sinks, and wet routes.", "If it contacts water: expect fire or toxic gas — evacuate, don't intervene with water.", "Skin contact: brush off dry solids first, then follow SDS flushing instructions."};
        if (glyph.equals("OX")) return new String[]{"Separate from fuels, oils, and organics by distance or firewall.", "Never use oil or grease on valves and tools near oxidizers (especially oxygen).", "Clean spills WITHOUT combustible absorbents — no sawdust.", "Fire: expect accelerated burning; isolate, cool, evacuate if fuel is involved."};
        if (glyph.equals("SA")) return new String[]{"Check an O2 meter before entering any space where gas may accumulate.", "Never enter to rescue — use confined-space supplied-air rescue procedures.", "Ventilate high and low depending on gas weight; monitor continuously.", "Victim: rescue only if safe; call emergency services; give 100% oxygen if available."};
        if (glyph.equals("ACID")) return new String[]{"Goggles + face shield, acid-resistant gloves, apron.", "Always add ACID TO WATER — never water to acid.", "Segregate from bases, metals, cyanides, and bleach.", "Spill: dike first, neutralize only with SDS-approved agents.", "Contact: flush 15+ minutes, remove clothing, medical follow-up."};
        if (glyph.equals("ALK")) return new String[]{"Goggles + face shield, caustic-resistant gloves, apron.", "Flush 15–60 minutes on contact — alkalis penetrate deeper than acids.", "Segregate from acids and reactive metals (aluminum, zinc).", "Spill: contain, neutralize per SDS.", "Eye contact: flush 15–60 minutes and go to the ER."};
        if (glyph.equals("COR")) return new String[]{"Full splash PPE: goggles (+face shield), gloves, apron.", "Eyewash and shower within a 10-second walk.", "Use secondary containment for storage and transfers.", "Inspect racks and containers monthly for corrosion damage.", "Contact: flush 15+ minutes; neutralize spills per SDS."};
        if (glyph.equals("☣")) return new String[]{"Open handling only in a biosafety cabinet; no work on the open bench.", "Minimize sharps; never recap needles.", "Decontaminate surfaces after use and immediately after spills.", "Dispose only via the biohazard/autoclave waste stream.", "Exposure: wash/flush, then report immediately for post-exposure evaluation."};
        if (glyph.equals("CRY")) return new String[]{"Loose insulated gloves, face shield; no cuffs, rings, or watches.", "Never seal cryogenic liquid in an unvented vessel.", "Ventilate; beware oxygen displacement and condensed-oxygen fire risk.", "Contact: flush with lukewarm water, never rub; treat as a burn.", "Let equipment warm slowly before refilling."};
        if (glyph.equals("☠")) return new String[]{"Handle in a ventilated enclosure; wear double gloves.", "Use dedicated tools; decontaminate the bench afterward.", "Label everything; never pipette by mouth.", "Post poison-control and antidote information where you work.", "Exposure: call poison control immediately; follow SDS first aid."};
        if (glyph.equals("☢")) return new String[]{"Only radiation-trained, dosimeter-wearing personnel handle these.", "Time, distance, shielding — use tongs and remote tools.", "Survey and log after every use.", "Contamination: restrict the area, call the RSO, don't spread it.", "Follow the RSO emergency plan for damaged or lost sources."};
        if (glyph.equals("EXP")) return new String[]{"Licensed magazine storage; keep quantities to a minimum.", "No sparks, flame, or impact; ground during any transfer.", "Only authorized, trained handlers; two-person rule where required.", "Suspect item: freeze the area and call EOD.", "Fire involving detonable material: evacuate — do not fight."};
        if (glyph.equals("GAS")) return new String[]{"Cylinders upright, capped, chained; caps on whenever moved.", "Use correct regulators only; never oil/grease oxygen fittings.", "Store away from heat; segregate full/empty and flammable/oxidizing.", "Leak: close the valve if safe; otherwise evacuate.", "Fire-heated cylinders: cool from a distance; evacuate if venting."};
        if (glyph.equals("IRR")) return new String[]{"Safety glasses and gloves; work ventilated.", "Avoid mists and dusts; keep containers closed.", "Contact: flush 15 minutes; leave the area if dizzy or drowsy.", "Check SDS for harmful-if-swallowed first aid.", "Segregate from stronger incompatible materials."};
        if (glyph.equals("♻")) return new String[]{"Prevent releases to drains and soil — use drip containment.", "Keep a spill kit (non-water absorbents) nearby.", "Report any environmental release — it is usually legally required.", "Dispose only through licensed hazardous-waste channels.", "Store away from drains and stormwater paths."};
        if (glyph.equals("HH")) return new String[]{"Use a fume hood or containment for open handling.", "Track cumulative exposure; follow the exposure-monitoring program.", "No skin contact: double nitrile or laminate gloves per SDS.", "Reproductive-risk staff: check the SDS before handling.", "Report suspected over-exposure for medical surveillance."};
        if (glyph.equals("CW")) return new String[]{"Evacuate upwind immediately; call emergency services and military EOD.", "Never enter without CBRN protection (SCBA + encapsulating suit).", "Decontaminate casualties with soap/water or prescribed kits.", "Medical care: nerve-agent antidotes and specialized treatment.", "Preserve the scene; only CBRN teams with detectors enter."};
        return null;
    }

    private NfpaSafety() {}
}