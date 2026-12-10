package com.yosep.fmm27legendeditor;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class FmsPatcher {

    public static class FreeAgentSlot {
        public int personBaseOff;
        public int pidxOff;
        public int playerIdx;
        public int playerOff;
        public int currentCa;
    }

    public static class SaveInfo {
        public String managerClub;
        public int fileSize;
        public int nameCount;
        public int playerCount;
        public int snStart, snCount;
        public int fnStart, fnCount;
        public int cnStart, cnCount;
        public int namesEnd;
        public int playerStart;
        public int[] strOff;
        public int[] strLen;
        public String[] names;
        public int[] playerOff;
        public List<FreeAgentSlot> freeAgentSlots = new ArrayList<>();
        public Map<String, Integer> fnMap = new HashMap<>();
        public Map<String, Integer> snMap = new HashMap<>();
        public Map<String, Integer> cnMap = new HashMap<>();
        public Map<Integer, List<Integer>> unusedCnByByteLen = new HashMap<>();
    }

    public static class InjectResult {
        public int injectedCount;
        public int skippedCount;
        public List<String> details = new ArrayList<>();
    }

    private static int readInt32(byte[] b, int off) {
        return (b[off] & 0xFF)
                | ((b[off + 1] & 0xFF) << 8)
                | ((b[off + 2] & 0xFF) << 16)
                | ((b[off + 3] & 0xFF) << 24);
    }

    private static short readInt16(byte[] b, int off) {
        return (short) ((b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8));
    }

    private static void writeInt32(byte[] b, int off, int val) {
        b[off] = (byte) (val & 0xFF);
        b[off + 1] = (byte) ((val >>> 8) & 0xFF);
        b[off + 2] = (byte) ((val >>> 16) & 0xFF);
        b[off + 3] = (byte) ((val >>> 24) & 0xFF);
    }

    private static void writeInt16(byte[] b, int off, int val) {
        b[off] = (byte) (val & 0xFF);
        b[off + 1] = (byte) ((val >>> 8) & 0xFF);
    }

    private static boolean isFF8(byte[] b, int off) {
        return b[off] == -1 && b[off + 1] == -1 && b[off + 2] == -1 && b[off + 3] == -1
                && b[off + 4] == -1 && b[off + 5] == -1 && b[off + 6] == -1 && b[off + 7] == -1;
    }

    public static SaveInfo analyze(byte[] b) {
        if (b == null || b.length < 20_000_000) {
            throw new IllegalArgumentException("File terlalu kecil untuk save FM 27 Mobile (.fms).");
        }
        SaveInfo info = new SaveInfo();
        info.fileSize = b.length;

        // 1. Read manager club preview string at offset 0
        int clubLen = readInt32(b, 0);
        if (clubLen > 0 && clubLen < 120) {
            info.managerClub = new String(b, 4, clubLen, StandardCharsets.UTF_8);
        } else {
            info.managerClub = "Unknown Club";
        }

        // 2. Parse Table 0 (String Table at offset 810)
        int nameCount = readInt32(b, 810);
        if (nameCount < 10_000 || nameCount > 500_000) {
            throw new IllegalArgumentException("Header String Table tidak cocok (offset 810 count=" + nameCount + "). Pastikan ini save FM 27 Mobile (.fms).");
        }
        info.nameCount = nameCount;
        info.strOff = new int[nameCount];
        info.strLen = new int[nameCount];
        info.names = new String[nameCount];
        int p = 814;
        for (int i = 0; i < nameCount; i++) {
            int len = readInt32(b, p);
            if (len < 0 || len > 500 || p + 4 + len > b.length) {
                throw new IllegalArgumentException("String Table rusak pada index " + i);
            }
            info.strOff[i] = p + 4;
            info.strLen[i] = len;
            info.names[i] = new String(b, p + 4, len, StandardCharsets.UTF_8);
            p += 4 + len;
        }
        info.namesEnd = p;

        // 3. Dynamically locate Player Table (FF*8 + playerCount followed by idx=0 and idx=1)
        int playerStart = -1;
        int playerCount = 0;
        int scanEnd = Math.min(b.length - 1000, p + 15_000_000);
        for (int i = p + 500_000; i < scanEnd; i++) {
            if (isFF8(b, i)) {
                int c = readInt32(b, i + 8);
                if (c > 10_000 && c < 120_000 && readInt32(b, i + 12) == 0) {
                    int n1 = readInt32(b, i + 12 + 82);
                    int n2 = readInt32(b, i + 12 + 101);
                    if (n1 == 1 || n2 == 1) {
                        playerStart = i + 12;
                        playerCount = c;
                        break;
                    }
                }
            }
        }
        if (playerStart < 0) {
            throw new IllegalArgumentException("Tabel Pemain tidak ditemukan di file save ini.");
        }
        info.playerStart = playerStart;
        info.playerCount = playerCount;
        info.playerOff = new int[playerCount];

        int pos = playerStart;
        for (int count = 0; count < playerCount; count++) {
            info.playerOff[count] = pos;
            if (count + 1 < playerCount) {
                if (pos + 86 <= b.length && readInt32(b, pos + 82) == count + 1) {
                    pos += 82;
                } else if (pos + 105 <= b.length && readInt32(b, pos + 101) == count + 1) {
                    pos += 101;
                } else {
                    int foundNext = -1;
                    for (int d = 60; d <= 260; d++) {
                        if (pos + d + 4 <= b.length && readInt32(b, pos + d) == count + 1) {
                            foundNext = pos + d;
                            break;
                        }
                    }
                    if (foundNext < 0) {
                        throw new IllegalArgumentException("Gagal memindai Player record #" + count);
                    }
                    pos = foundNext;
                }
            }
        }

        // 4. Dynamically locate Surname, FirstName, CommonName 16-byte tables
        int startNameScan = Math.max(pos, b.length / 3);
        for (int i = startNameScan; i < b.length - 1_500_000; i++) {
            if (isFF8(b, i)) {
                int c1 = readInt32(b, i + 8);
                if (c1 > 20_000 && c1 < 120_000) {
                    int next1 = i + 12 + c1 * 16;
                    if (next1 + 12 < b.length && isFF8(b, next1)) {
                        int c2 = readInt32(b, next1 + 8);
                        if (c2 > 10_000 && c2 < 90_000) {
                            int next2 = next1 + 12 + c2 * 16;
                            if (next2 + 12 < b.length && isFF8(b, next2)) {
                                int c3 = readInt32(b, next2 + 8);
                                if (c3 > 3_000 && c3 < 50_000) {
                                    info.snStart = i + 12;
                                    info.snCount = c1;
                                    info.fnStart = next1 + 12;
                                    info.fnCount = c2;
                                    info.cnStart = next2 + 12;
                                    info.cnCount = c3;
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }
        if (info.snStart == 0) {
            throw new IllegalArgumentException("Tabel Nama (Surname/FirstName/CommonName) tidak ditemukan.");
        }

        for (int i = 0; i < info.fnCount; i++) {
            int sidx = readInt32(b, info.fnStart + i * 16);
            if (sidx >= 0 && sidx < nameCount) {
                String key = info.names[sidx].toLowerCase(Locale.ROOT);
                if (!info.fnMap.containsKey(key)) info.fnMap.put(key, i);
            }
        }
        for (int i = 0; i < info.snCount; i++) {
            int sidx = readInt32(b, info.snStart + i * 16);
            if (sidx >= 0 && sidx < nameCount) {
                String key = info.names[sidx].toLowerCase(Locale.ROOT);
                if (!info.snMap.containsKey(key)) info.snMap.put(key, i);
            }
        }
        for (int i = 0; i < info.cnCount; i++) {
            int sidx = readInt32(b, info.cnStart + i * 16);
            if (sidx >= 0 && sidx < nameCount) {
                String key = info.names[sidx].toLowerCase(Locale.ROOT);
                if (!info.cnMap.containsKey(key)) info.cnMap.put(key, i);
            }
        }

        // 5. Scan Person Table to track used CommonNames AND find low-CA Free Agent slots
        Set<Integer> usedCn = new HashSet<>();
        Set<Integer> seenPlayerIdx = new HashSet<>();

        for (int i = info.namesEnd + 100; i < info.playerStart - 100; i++) {
            if (isFF8(b, i + 4)) {
                int pidx = readInt32(b, i);
                if (pidx < 0 || pidx >= playerCount || seenPlayerIdx.contains(pidx)) continue;

                int baseOff = -1;
                for (int back = 50; back <= 70; back++) {
                    short yr = readInt16(b, i - back + 22);
                    short dy = readInt16(b, i - back + 20);
                    if (yr >= 1965 && yr <= 2014 && dy >= 0 && dy <= 366) {
                        int fn = readInt32(b, i - back + 8);
                        int sn = readInt32(b, i - back + 12);
                        int cn = readInt32(b, i - back + 16);
                        if (fn >= 0 && fn < info.fnCount && sn >= 0 && sn < info.snCount
                                && (cn == -1 || (cn >= 0 && cn < info.cnCount))) {
                            baseOff = i - back;
                            if (cn >= 0) usedCn.add(cn);
                            break;
                        }
                    }
                }
                if (baseOff >= 0) {
                    seenPlayerIdx.add(pidx);
                    // Check if Free Agent: ClubID at i - 18 == -1 (FF FF FF FF)
                    if (b[i - 18] == -1 && b[i - 17] == -1 && b[i - 16] == -1 && b[i - 15] == -1) {
                        int po = info.playerOff[pidx];
                        short ca = readInt16(b, po + 59);
                        if (ca >= 1 && ca <= 110) {
                            FreeAgentSlot slot = new FreeAgentSlot();
                            slot.personBaseOff = baseOff;
                            slot.pidxOff = i;
                            slot.playerIdx = pidx;
                            slot.playerOff = po;
                            slot.currentCa = ca;
                            info.freeAgentSlots.add(slot);
                        }
                    }
                }
            }
        }

        // Sort Free Agent slots by lowest CA first (so we only replace obscure low-tier free agents)
        Collections.sort(info.freeAgentSlots, new Comparator<FreeAgentSlot>() {
            @Override
            public int compare(FreeAgentSlot a, FreeAgentSlot c) {
                return Integer.compare(a.currentCa, c.currentCa);
            }
        });

        // Collect unused CommonName entries grouped by exact UTF-8 byte length for Zero-Shift patching
        // Also ensure the underlying strIdx in Table 0 is referenced ONLY by this single CommonName entry
        int[] strRefCount = new int[nameCount];
        for (int i = 0; i < info.snCount; i++) {
            int sidx = readInt32(b, info.snStart + i * 16);
            if (sidx >= 0 && sidx < nameCount) strRefCount[sidx]++;
        }
        for (int i = 0; i < info.fnCount; i++) {
            int sidx = readInt32(b, info.fnStart + i * 16);
            if (sidx >= 0 && sidx < nameCount) strRefCount[sidx]++;
        }
        for (int i = 0; i < info.cnCount; i++) {
            int sidx = readInt32(b, info.cnStart + i * 16);
            if (sidx >= 0 && sidx < nameCount) strRefCount[sidx]++;
        }

        for (int i = 0; i < info.cnCount; i++) {
            if (usedCn.contains(i)) continue;
            int sidx = readInt32(b, info.cnStart + i * 16);
            if (sidx >= 0 && sidx < nameCount && strRefCount[sidx] == 1) {
                int len = info.strLen[sidx];
                List<Integer> bucket = info.unusedCnByByteLen.get(len);
                if (bucket == null) {
                    bucket = new ArrayList<>();
                    info.unusedCnByByteLen.put(len, bucket);
                }
                bucket.add(i);
            }
        }

        return info;
    }

    public static InjectResult injectLegends(byte[] b, SaveInfo info, List<LegendCatalog.Legend> legends, int baseBirthYear) {
        InjectResult res = new InjectResult();
        int slotIdx = 0;

        for (int k = 0; k < legends.size(); k++) {
            LegendCatalog.Legend leg = legends.get(k);
            if (!leg.selected) continue;
            if (slotIdx >= info.freeAgentSlots.size()) {
                res.skippedCount++;
                res.details.add("SKIP (slot habis): " + leg.displayName);
                continue;
            }

            FreeAgentSlot slot = info.freeAgentSlots.get(slotIdx++);
            int baseOff = slot.personBaseOff;
            int pidxOff = slot.pidxOff;
            int po = slot.playerOff;

            // 1. Resolve Name (100% Zero-Shift!)
            String fnKey = leg.firstName.toLowerCase(Locale.ROOT);
            String snKey = leg.surname.toLowerCase(Locale.ROOT);
            String cnKey = leg.commonName.toLowerCase(Locale.ROOT);

            boolean nameApplied = false;
            if (!cnKey.isEmpty() && info.cnMap.containsKey(cnKey)) {
                writeInt32(b, baseOff + 16, info.cnMap.get(cnKey));
                nameApplied = true;
            } else if (!fnKey.isEmpty() && !snKey.isEmpty() && info.fnMap.containsKey(fnKey) && info.snMap.containsKey(snKey)) {
                writeInt32(b, baseOff + 8, info.fnMap.get(fnKey));
                writeInt32(b, baseOff + 12, info.snMap.get(snKey));
                writeInt32(b, baseOff + 16, -1);
                nameApplied = true;
            } else {
                // Zero-shift in-place UTF-8 overwrite of an unused, unique CommonName entry of exact same byte length
                String targetName = !leg.commonName.isEmpty() ? leg.commonName : leg.displayName;
                byte[] utf8 = targetName.getBytes(StandardCharsets.UTF_8);
                int cnIdx = popUnusedCn(info, utf8.length);
                if (cnIdx < 0) {
                    // Fallback: pad with space or trim 1 char if exact length exhausted (very rare)
                    for (int tryLen = utf8.length + 1; tryLen <= utf8.length + 3 && cnIdx < 0; tryLen++) {
                        cnIdx = popUnusedCn(info, tryLen);
                        if (cnIdx >= 0) {
                            byte[] padded = new byte[tryLen];
                            System.arraycopy(utf8, 0, padded, 0, utf8.length);
                            for (int z = utf8.length; z < tryLen; z++) padded[z] = ' ';
                            utf8 = padded;
                        }
                    }
                }
                if (cnIdx >= 0) {
                    int sidx = readInt32(b, info.cnStart + cnIdx * 16);
                    System.arraycopy(utf8, 0, b, info.strOff[sidx], utf8.length);
                    writeInt32(b, baseOff + 16, cnIdx);
                    nameApplied = true;
                }
            }

            if (!nameApplied) {
                res.skippedCount++;
                res.details.add("SKIP (nama): " + leg.displayName);
                continue;
            }

            // 2. Young Age DOB (spread across baseBirthYear and baseBirthYear + 1 -> e.g. 18-20 yrs old)
            int birthYear = baseBirthYear + (k % 2);
            writeInt16(b, baseOff + 20, leg.dobDay);
            writeInt16(b, baseOff + 22, birthYear);

            // 3. Nationality
            writeInt16(b, baseOff + 24, leg.nationId);

            // 4. Elite Personality / Hidden Mental attributes (8 bytes right before PlayerIdx)
            byte[] personality = new byte[] { 17, 19, 8, 17, 19, 19, 16, 17 };
            System.arraycopy(personality, 0, b, pidxOff - 8, 8);

            // 5. Prime Attributes (34 bytes at +08..+41)
            System.arraycopy(leg.attrTemplate, 0, b, po + 8, 34);

            // 6. Positions (15 bytes at +42..+56) + Feet (+57, +58)
            System.arraycopy(leg.positions, 0, b, po + 42, 15);
            b[po + 57] = (byte) leg.leftFoot;
            b[po + 58] = (byte) leg.rightFoot;

            // 7. Prime CA & PA (+59..+62)
            writeInt16(b, po + 59, leg.ca);
            writeInt16(b, po + 61, leg.pa);

            // 8. World-Class Reputation (+63..+68)
            int worldRep = Math.min(9800, 8200 + (leg.ca - 180) * 90);
            writeInt16(b, po + 63, worldRep);
            writeInt16(b, po + 65, worldRep);
            writeInt16(b, po + 67, worldRep - 200);

            // 9. Height & Weight (+74..+77)
            writeInt16(b, po + 74, leg.height);
            writeInt16(b, po + 76, leg.weight);

            res.injectedCount++;
            res.details.add(leg.displayName + " (" + leg.posLabel + ", lahir " + birthYear + ", CA " + leg.ca + "/PA " + leg.pa + ")");
        }

        return res;
    }

    private static int popUnusedCn(SaveInfo info, int byteLen) {
        List<Integer> bucket = info.unusedCnByByteLen.get(byteLen);
        if (bucket == null || bucket.isEmpty()) return -1;
        return bucket.remove(bucket.size() - 1);
    }
}
