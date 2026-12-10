package com.yosep.fmm27legendeditor;

import java.util.ArrayList;
import java.util.List;

public class LegendCatalog {

    public static class Legend {
        public final String displayName;
        public final String firstName;
        public final String surname;
        public final String commonName;
        public final String roleTag;   // FW, MF, DF, GK
        public final String posLabel;  // e.g. "AML/AMC/ST"
        public final int nationId;
        public final String nationName;
        public final int ca;
        public final int pa;
        public final int height;
        public final int weight;
        public final int leftFoot;
        public final int rightFoot;
        public final byte[] positions; // 15 bytes: GK,SW,DL,DC,DR,DM,ML,MC,MR,AML,AMC,AMR,ST,WBL,WBR
        public final byte[] attrTemplate; // 34 bytes (+08..+41)
        public final int dobDay;
        public boolean selected = true;

        public Legend(String displayName, String firstName, String surname, String commonName,
                      String roleTag, String posLabel, int nationId, String nationName,
                      int ca, int pa, int height, int weight, int leftFoot, int rightFoot,
                      int[] pos15, byte[] attrTemplate, int dobDay) {
            this.displayName = displayName;
            this.firstName = firstName;
            this.surname = surname;
            this.commonName = commonName;
            this.roleTag = roleTag;
            this.posLabel = posLabel;
            this.nationId = nationId;
            this.nationName = nationName;
            this.ca = ca;
            this.pa = pa;
            this.height = height;
            this.weight = weight;
            this.leftFoot = leftFoot;
            this.rightFoot = rightFoot;
            this.positions = new byte[15];
            for (int i = 0; i < 15; i++) this.positions[i] = (byte) pos15[i];
            this.attrTemplate = attrTemplate;
            this.dobDay = dobDay;
        }
    }

    // Verified Nation IDs from FM 27 Mobile save database
    public static final int NAT_BRAZIL = 189;
    public static final int NAT_ARGENTINA = 187;
    public static final int NAT_PORTUGAL = 162;
    public static final int NAT_FRANCE = 143;
    public static final int NAT_SPAIN = 170;
    public static final int NAT_ITALY = 150;
    public static final int NAT_ENGLAND = 139;
    public static final int NAT_GERMANY = 145;
    public static final int NAT_NETHERLANDS = 158;
    public static final int NAT_BELGIUM = 131;
    public static final int NAT_CROATIA = 135;
    public static final int NAT_URUGUAY = 195;
    public static final int NAT_SWEDEN = 171;
    public static final int NAT_POLAND = 161;
    public static final int NAT_IVORY_COAST = 19;
    public static final int NAT_CAMEROON = 6;
    public static final int NAT_WALES = 175;
    public static final int NAT_SERBIA = 176;
    public static final int NAT_CZECHIA = 137;

    // Authentic 34-byte FM 27 Mobile Prime Attribute Templates extracted from real 175-192 CA stars
    public static final byte[] TPL_ST_TARGET = hex("CE01CE53030F11FD231212120E0F100F0E0A0D070A11FE4ACE0D0C9C9C109C9C9C9C");
    public static final byte[] TPL_ST_COMPLETE = hex("DEF2C03310100F1A1A100C101011130D0B0A11090C131A1AB60C0C9C9C0C9C9C9C9C");
    public static final byte[] TPL_WF_SPEED = hex("FC24CE3F0D0A080E1008130C0F120E060E070D0E0B121121CE0C129C9C109C9C9C9C");
    public static final byte[] TPL_WF_SKILL = hex("202FD0F6040909140D0D0E0C0E130F090E060A0C0F0F291CD10C139C9C129C9C9C9C");
    public static final byte[] TPL_CAM = hex("E21E021D020E0C22040F0F0F10110F11110D0F0F0B0D0B1DE310129C9C0F9C9C9C9C");
    public static final byte[] TPL_CM_B2B = hex("09001DD7EC0E0E072E130D0E120F130D1005100E100BFDFF11110A9C9C0D9C9C9C9C");
    public static final byte[] TPL_DM = hex("CEED14EC010D100D22100D10110F120D12060E0A080B0EF62210099C9C0C9C9C9C9C");
    public static final byte[] TPL_CB = hex("9CDA16BC9E12121616110E120D101111120212070D0B02D0160F0A9C9C0C9C9C9C9C");
    public static final byte[] TPL_FB = hex("110CFEF1EE0B0B14020D120C120E11100F050F0F0D0AFD3407110E9C9C0F9C9C9C9C");
    public static final byte[] TPL_GK = hex("9CCE9C9C9C0A13EC090E0B0F080C1008130A0E0F0705CE9C090C0E09090D1D27F600");

    private static byte[] hex(String s) {
        byte[] out = new byte[s.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(s.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    // Positions order: 0:GK, 1:SW, 2:DL, 3:DC, 4:DR, 5:DM, 6:ML, 7:MC, 8:MR, 9:AML, 10:AMC, 11:AMR, 12:ST, 13:WBL, 14:WBR
    private static int[] pos(int... pairs) {
        int[] p = new int[15];
        for (int i = 0; i < 15; i++) p[i] = 1;
        for (int i = 0; i < pairs.length; i += 2) p[pairs[i]] = pairs[i + 1];
        return p;
    }

    public static List<Legend> createDefaultLegends() {
        List<Legend> list = new ArrayList<>();

        // === FORWARDS & WINGERS (21) ===
        list.add(new Legend("Neymar", "", "", "Neymar", "FW", "AML/AMC/ST", NAT_BRAZIL, "Brazil", 192, 198, 175, 68, 16, 20, pos(9,20,10,18,12,16,6,14), TPL_WF_SKILL, 35));
        list.add(new Legend("Lionel Messi", "Lionel", "Messi", "", "FW", "AMR/AMC/ST", NAT_ARGENTINA, "Argentina", 196, 200, 170, 72, 20, 14, pos(11,20,10,20,12,18,8,15), TPL_WF_SKILL, 174));
        list.add(new Legend("Cristiano Ronaldo", "Cristiano", "Ronaldo", "Cristiano Ronaldo", "FW", "AML/ST/AMR", NAT_PORTUGAL, "Portugal", 196, 200, 187, 83, 17, 20, pos(9,20,12,20,11,18,6,15), TPL_WF_SPEED, 35));
        list.add(new Legend("Ronaldinho", "", "", "Ronaldinho", "FW", "AML/AMC", NAT_BRAZIL, "Brazil", 194, 199, 181, 80, 15, 20, pos(9,20,10,20,12,15,6,14), TPL_WF_SKILL, 80));
        list.add(new Legend("Kaká", "", "", "Kaká", "FW", "AMC/ST", NAT_BRAZIL, "Brazil", 190, 196, 186, 78, 14, 20, pos(10,20,12,16,7,15,9,14), TPL_CAM, 112));
        list.add(new Legend("Thierry Henry", "Thierry", "Henry", "", "FW", "ST/AML", NAT_FRANCE, "France", 193, 198, 188, 83, 15, 20, pos(12,20,9,19,6,14), TPL_WF_SPEED, 229));
        list.add(new Legend("Zlatan Ibrahimović", "Zlatan", "Ibrahimović", "", "FW", "ST/AMC", NAT_SWEDEN, "Sweden", 189, 195, 195, 95, 16, 20, pos(12,20,10,15), TPL_ST_TARGET, 276));
        list.add(new Legend("Wayne Rooney", "Wayne", "Rooney", "", "FW", "ST/AMC/AML", NAT_ENGLAND, "England", 188, 194, 176, 82, 15, 20, pos(12,20,10,19,9,15,7,14), TPL_ST_COMPLETE, 297));
        list.add(new Legend("Luis Suárez", "Luis", "Suárez", "", "FW", "ST/AMR", NAT_URUGUAY, "Uruguay", 191, 196, 182, 83, 15, 20, pos(12,20,11,15,9,14), TPL_ST_COMPLETE, 23));
        list.add(new Legend("Didier Drogba", "Didier", "Drogba", "Didier Drogba", "FW", "ST", NAT_IVORY_COAST, "Ivory Coast", 187, 193, 189, 88, 14, 20, pos(12,20), TPL_ST_TARGET, 70));
        list.add(new Legend("Fernando Torres", "Fernando", "Torres", "", "FW", "ST", NAT_SPAIN, "Spain", 186, 193, 186, 78, 14, 20, pos(12,20,9,13), TPL_WF_SPEED, 79));
        list.add(new Legend("Samuel Eto'o", "Samuel", "Eto'o", "", "FW", "ST/AMR", NAT_CAMEROON, "Cameroon", 188, 194, 180, 75, 15, 20, pos(12,20,11,16,9,15), TPL_WF_SPEED, 69));
        list.add(new Legend("Arjen Robben", "Arjen", "Robben", "Arjen Robben", "FW", "AMR/MR", NAT_NETHERLANDS, "Netherlands", 189, 195, 180, 80, 20, 9, pos(11,20,8,17,9,15), TPL_WF_SPEED, 22));
        list.add(new Legend("Franck Ribéry", "Franck", "Ribéry", "Franck Ribéry", "FW", "AML/ML/AMC", NAT_FRANCE, "France", 188, 194, 170, 72, 15, 20, pos(9,20,6,17,10,16,11,15), TPL_WF_SKILL, 97));
        list.add(new Legend("Gareth Bale", "Gareth", "Bale", "", "FW", "AMR/AML/ST", NAT_WALES, "Wales", 188, 195, 185, 81, 20, 12, pos(11,20,9,18,12,16,2,14), TPL_WF_SPEED, 197));
        list.add(new Legend("Eden Hazard", "Eden", "Hazard", "", "FW", "AML/AMC", NAT_BELGIUM, "Belgium", 189, 195, 175, 74, 15, 20, pos(9,20,10,18,6,15,11,14), TPL_WF_SKILL, 6));
        list.add(new Legend("Sergio Agüero", "Sergio", "Agüero", "", "FW", "ST", NAT_ARGENTINA, "Argentina", 189, 195, 173, 70, 15, 20, pos(12,20,10,14), TPL_ST_COMPLETE, 153));
        list.add(new Legend("Karim Benzema", "Karim", "Benzema", "", "FW", "ST/AMC", NAT_FRANCE, "France", 189, 194, 185, 81, 16, 20, pos(12,20,10,16,9,13), TPL_ST_COMPLETE, 352));
        list.add(new Legend("Robert Lewandowski", "Robert", "Lewandowski", "", "FW", "ST", NAT_POLAND, "Poland", 191, 196, 185, 81, 16, 20, pos(12,20), TPL_ST_TARGET, 233));
        list.add(new Legend("David Villa", "David", "Villa", "", "FW", "ST/AML", NAT_SPAIN, "Spain", 187, 193, 175, 69, 17, 20, pos(12,20,9,18), TPL_ST_COMPLETE, 337));
        list.add(new Legend("Robin van Persie", "Robin", "van Persie", "", "FW", "ST/AMR", NAT_NETHERLANDS, "Netherlands", 187, 193, 183, 71, 20, 13, pos(12,20,11,15,10,14), TPL_ST_COMPLETE, 218));

        // === MIDFIELDERS (17) ===
        list.add(new Legend("Xavi", "", "", "Xavi", "MF", "MC/DM/AMC", NAT_SPAIN, "Spain", 193, 198, 170, 67, 14, 20, pos(7,20,5,17,10,17), TPL_DM, 24));
        list.add(new Legend("Andrés Iniesta", "Andrés", "Iniesta", "", "MF", "MC/AMC/AML", NAT_SPAIN, "Spain", 192, 197, 171, 68, 16, 20, pos(7,20,10,19,9,18,6,15), TPL_CAM, 131));
        list.add(new Legend("Andrea Pirlo", "Andrea", "Pirlo", "Andrea Pirlo", "MF", "DM/MC", NAT_ITALY, "Italy", 190, 196, 177, 68, 16, 20, pos(5,20,7,19,10,15), TPL_DM, 139));
        list.add(new Legend("Steven Gerrard", "Steven", "Gerrard", "", "MF", "MC/AMC/DM", NAT_ENGLAND, "England", 189, 195, 183, 83, 14, 20, pos(7,20,10,18,5,16,8,15), TPL_CM_B2B, 150));
        list.add(new Legend("Frank Lampard", "Frank", "Lampard", "", "MF", "MC/AMC", NAT_ENGLAND, "England", 188, 194, 184, 89, 15, 20, pos(7,20,10,19,5,14), TPL_CAM, 171));
        list.add(new Legend("Paul Scholes", "Paul", "Scholes", "", "MF", "MC/AMC/DM", NAT_ENGLAND, "England", 188, 194, 168, 71, 14, 20, pos(7,20,10,18,5,16), TPL_CAM, 320));
        list.add(new Legend("Luka Modrić", "Luka", "Modrić", "", "MF", "MC/AMC/DM", NAT_CROATIA, "Croatia", 191, 196, 172, 66, 16, 20, pos(7,20,10,18,5,16), TPL_CAM, 251));
        list.add(new Legend("Toni Kroos", "Toni", "Kroos", "Toni Kroos", "MF", "MC/DM", NAT_GERMANY, "Germany", 189, 195, 183, 76, 18, 20, pos(7,20,5,18,10,16), TPL_DM, 3));
        list.add(new Legend("Sergio Busquets", "Sergio", "Busquets", "", "MF", "DM/MC", NAT_SPAIN, "Spain", 188, 194, 189, 76, 14, 20, pos(5,20,7,16,3,13), TPL_DM, 197));
        list.add(new Legend("Yaya Touré", "Yaya", "Touré", "", "MF", "MC/DM/AMC", NAT_IVORY_COAST, "Ivory Coast", 188, 194, 188, 90, 15, 20, pos(7,20,5,18,10,17), TPL_CM_B2B, 133));
        list.add(new Legend("Mesut Özil", "Mesut", "Özil", "Mesut Özil", "MF", "AMC/AMR", NAT_GERMANY, "Germany", 187, 194, 180, 76, 20, 11, pos(10,20,11,16,9,15,7,14), TPL_CAM, 288));
        list.add(new Legend("David Silva", "David", "Silva", "", "MF", "AMC/MC/AML", NAT_SPAIN, "Spain", 187, 193, 173, 67, 20, 12, pos(10,20,7,18,9,17,6,15), TPL_CAM, 7));
        list.add(new Legend("Cesc Fàbregas", "Cesc", "Fàbregas", "", "MF", "MC/AMC", NAT_SPAIN, "Spain", 186, 193, 179, 77, 14, 20, pos(7,20,10,19,5,14), TPL_CAM, 124));
        list.add(new Legend("Wesley Sneijder", "Wesley", "Sneijder", "Wesley Sneijder", "MF", "AMC/MC", NAT_NETHERLANDS, "Netherlands", 187, 193, 170, 67, 19, 20, pos(10,20,7,17,9,14), TPL_CAM, 160));
        list.add(new Legend("Bastian Schweinsteiger", "Bastian", "Schweinsteiger", "Schweinsteiger", "MF", "MC/DM", NAT_GERMANY, "Germany", 186, 192, 183, 79, 15, 20, pos(7,20,5,19,8,14), TPL_CM_B2B, 213));
        list.add(new Legend("N'Golo Kanté", "N'Golo", "Kanté", "", "MF", "DM/MC", NAT_FRANCE, "France", 188, 194, 168, 70, 14, 20, pos(5,20,7,20), TPL_CM_B2B, 88));
        list.add(new Legend("Clarence Seedorf", "Clarence", "Seedorf", "", "MF", "MC/AMC/DM", NAT_NETHERLANDS, "Netherlands", 186, 192, 176, 76, 16, 20, pos(7,20,10,17,5,16,6,14), TPL_CM_B2B, 91));

        // === DEFENDERS (17) ===
        list.add(new Legend("Sergio Ramos", "Sergio", "Ramos", "", "DF", "DC/DR", NAT_SPAIN, "Spain", 190, 195, 184, 82, 14, 20, pos(3,20,4,17), TPL_CB, 89));
        list.add(new Legend("Paolo Maldini", "Paolo", "Maldini", "", "DF", "DC/DL", NAT_ITALY, "Italy", 193, 198, 186, 77, 19, 20, pos(3,20,2,20), TPL_CB, 177));
        list.add(new Legend("Alessandro Nesta", "Alessandro", "Nesta", "", "DF", "DC", NAT_ITALY, "Italy", 191, 196, 187, 79, 13, 20, pos(3,20), TPL_CB, 78));
        list.add(new Legend("Fabio Cannavaro", "Fabio", "Cannavaro", "", "DF", "DC", NAT_ITALY, "Italy", 190, 195, 176, 75, 13, 20, pos(3,20,4,14), TPL_CB, 256));
        list.add(new Legend("Carles Puyol", "Carles", "Puyol", "Carles Puyol", "DF", "DC/DR", NAT_SPAIN, "Spain", 189, 194, 178, 80, 14, 20, pos(3,20,4,16,2,14), TPL_CB, 103));
        list.add(new Legend("John Terry", "John", "Terry", "", "DF", "DC", NAT_ENGLAND, "England", 188, 193, 187, 90, 16, 20, pos(3,20), TPL_CB, 341));
        list.add(new Legend("Rio Ferdinand", "Rio", "Ferdinand", "", "DF", "DC", NAT_ENGLAND, "England", 188, 194, 189, 87, 14, 20, pos(3,20), TPL_CB, 311));
        list.add(new Legend("Nemanja Vidić", "Nemanja", "Vidić", "Nemanja Vidić", "DF", "DC", NAT_SERBIA, "Serbia", 188, 194, 190, 84, 13, 20, pos(3,20), TPL_CB, 294));
        list.add(new Legend("Philipp Lahm", "Philipp", "Lahm", "Philipp Lahm", "DF", "DR/DL/DM", NAT_GERMANY, "Germany", 190, 195, 170, 66, 16, 20, pos(4,20,2,19,5,18,14,18), TPL_FB, 315));
        list.add(new Legend("Dani Alves", "", "", "Dani Alves", "DF", "DR/WBR/MR", NAT_BRAZIL, "Brazil", 189, 194, 172, 68, 13, 20, pos(4,20,14,20,8,16), TPL_FB, 126));
        list.add(new Legend("Marcelo", "", "", "Marcelo", "DF", "DL/WBL/ML", NAT_BRAZIL, "Brazil", 188, 194, 174, 75, 20, 13, pos(2,20,13,20,6,16), TPL_FB, 132));
        list.add(new Legend("Ashley Cole", "Ashley", "Cole", "", "DF", "DL/WBL", NAT_ENGLAND, "England", 187, 193, 176, 66, 20, 12, pos(2,20,13,18), TPL_FB, 354));
        list.add(new Legend("Roberto Carlos", "", "", "Roberto Carlos", "DF", "DL/WBL/ML", NAT_BRAZIL, "Brazil", 190, 195, 168, 70, 20, 11, pos(2,20,13,20,6,16), TPL_FB, 100));
        list.add(new Legend("Giorgio Chiellini", "Giorgio", "Chiellini", "Chiellini", "DF", "DC/DL", NAT_ITALY, "Italy", 188, 193, 187, 85, 20, 12, pos(3,20,2,15), TPL_CB, 226));
        list.add(new Legend("Thiago Silva", "", "", "Thiago Silva", "DF", "DC", NAT_BRAZIL, "Brazil", 188, 194, 183, 79, 14, 20, pos(3,20), TPL_CB, 265));
        list.add(new Legend("Virgil van Dijk", "Virgil", "van Dijk", "", "DF", "DC", NAT_NETHERLANDS, "Netherlands", 190, 196, 195, 92, 14, 20, pos(3,20), TPL_CB, 188));
        list.add(new Legend("Javier Zanetti", "Javier", "Zanetti", "", "DF", "DR/DL/DM/MC", NAT_ARGENTINA, "Argentina", 188, 194, 178, 75, 16, 20, pos(4,20,2,18,5,18,7,17), TPL_FB, 222));

        // === GOALKEEPERS (5) ===
        list.add(new Legend("Gianluigi Buffon", "Gianluigi", "Buffon", "", "GK", "GK", NAT_ITALY, "Italy", 193, 198, 192, 91, 13, 20, pos(0,20), TPL_GK, 27));
        list.add(new Legend("Iker Casillas", "Iker", "Casillas", "Iker Casillas", "GK", "GK", NAT_SPAIN, "Spain", 191, 196, 182, 84, 20, 13, pos(0,20), TPL_GK, 140));
        list.add(new Legend("Manuel Neuer", "Manuel", "Neuer", "", "GK", "GK", NAT_GERMANY, "Germany", 193, 198, 193, 92, 16, 20, pos(0,20), TPL_GK, 86));
        list.add(new Legend("Petr Čech", "Petr", "Čech", "", "GK", "GK", NAT_CZECHIA, "Czechia", 189, 195, 196, 90, 20, 13, pos(0,20), TPL_GK, 140));
        list.add(new Legend("Edwin van der Sar", "Edwin", "van der Sar", "van der Sar", "GK", "GK", NAT_NETHERLANDS, "Netherlands", 189, 194, 197, 83, 15, 20, pos(0,20), TPL_GK, 302));

        return list;
    }
}
