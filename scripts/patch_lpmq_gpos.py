#!/usr/bin/env python3
"""Apply OpenType GPOS typographic polish to LPMQ Isep Misbah (`lpmq_isep_misbah.ttf`).

Appends non-destructive GPOS lookups (strictly AFTER all 171 stock LPMQ `curs`/`mark`/`kern`
lookups) so cursive joins and `ss05`..`ss10` ligature sets remain 100% intact while fixing:

1. Balanced Tail Clearance (`و`, `ؤ`, `ر`, `ز`):
   - Stock LPMQ gives right-joining tail glyphs aggressive negative left sidebearings
     (`-199` to `-381` font units) with zero `kern` pushback, causing tails to invade the
     next letter's area (`قُلُوْبِهِمْ`) and collide with kasrah/tanwin (`الْمَغْضُوْبِ`,
     `وَالصَّلٰوةِ`, `حَيٰوةٍ`, `بِمَعْرُوْفٍ`, `خَوْفٍ`).
   - Uses `ChainContextPos` (input length 1, `IgnoreMarks`) instead of `PairPos` so
     consecutive tail letters (`رُوْفٍ` in `بِمَعْرُوْفٍ`) never skip the second tail.
   - Adds a contextual below-mark bonus when a high-ink letter following a tail carries
     `kasrah` or `tanwin kasrah`, keeping `اٰمَنُوْا` / `صِرَاطَ` / `وَالصَّلٰوةَ` tight
     while giving `وَالصَّلٰوةِ` / `حَيٰوةٍ` / `بِمَعْرُوْفٍ` crisp separation.

2. Harakat-to-Glyph & Harakat-to-Harakat Clearance:
   - `الضَّاۤلِّيْنَ` / `بِمَبْعُوْثِيْنَ`: kasrah before `ya.tengah.naik` clears `ي`'s right dot.
   - `الرَّحِيْمِ` / `مُّسْتَقِيْمٍ`: kasrah/tanwin-kasrah on final `م` after `ي` drops below
     `ي`'s dots while staying clear of `م`'s left descending tail.
   - `فِيْ` / `الَّتِيْ` / `اِنِّيْ` / `فِى` (2,048x): kasrah clears the sweeping return stroke of
     tucked final `ي`/`ى` (`uniFEF2`/`uniFEF0`).
   - `اَرْبَابًا` (narrow tooth + tanwin fathah before `ـا`), `اَلَآ` (`لَ` before `آ`),
     `قُلُوْبِهِمْ` (`قُ` before `ل`), `اَمْوَالِهِمْ` (`لِهِ`), `الْبُيُوْتَ` (`بُيُ`),
     `اٰلَافٍ` (`اٰلَ`).

3. Iqlab Small Mim (`ۢ` U+06E2) Clearance:
   - Stock LPMQ leaves `uni06E2` at `(dx=0, dy=0)` on final tanwin/shaddah clusters
     (`صُمٌّۢ`, `بَصِيْرٌۢ`, `مُحِيْطٌۢ`, `عَلِيْمٌۢ`, `جَزَاۤءًۢ`, `جَنَّةٍۢ`, `عُتُلٍّۢ`)
     and too low on mid-word `نْۢ` (`اَنْۢبِـُٔوْنِيْ`, `سُنْۢبُلَةٍ`), causing 106 overlaps
     across the 215 `ۢ` words in the Quran (and DstOut clipping in Guided Mode).
   - Drops all 106 -> 0 overlaps across all 215 words.

Run on an already-GSUB-patched (or stock) `lpmq_isep_misbah.ttf`. Idempotent.
"""

import struct
import sys

STOCK_GPOS_LOOKUP_COUNT = 171
PATCHED_GPOS_LOOKUP_COUNT = 240


def calc_checksum(data: bytes) -> int:
    pad = (4 - (len(data) % 4)) % 4
    padded = data + b"\x00" * pad
    total = 0
    for i in range(0, len(padded), 4):
        total = (total + struct.unpack(">I", padded[i : i + 4])[0]) & 0xFFFFFFFF
    return total


def parse_ttf(data: bytes):
    sfnt_ver, num_tables, _, _, _ = struct.unpack(">IHHHH", data[:12])
    tables = {}
    for i in range(num_tables):
        off = 12 + i * 16
        tag = data[off : off + 4].decode("latin1")
        _, offset, length = struct.unpack(">III", data[off + 4 : off + 16])
        tables[tag] = data[offset : offset + length]
    return sfnt_ver, tables


def build_ttf(sfnt_ver: int, tables: dict) -> bytes:
    tags = sorted(tables.keys())
    num_tables = len(tags)
    entry_sel = 0
    while (1 << (entry_sel + 1)) <= num_tables:
        entry_sel += 1
    search_range = (1 << entry_sel) * 16
    range_shift = num_tables * 16 - search_range

    head = bytearray(tables["head"])
    head[8:12] = b"\x00\x00\x00\x00"
    tables = dict(tables)
    tables["head"] = bytes(head)

    offset = 12 + num_tables * 16
    records = []
    body = bytearray()
    head_offset = 0
    for tag in tags:
        raw = tables[tag]
        csum = calc_checksum(raw)
        if tag == "head":
            head_offset = offset
        records.append((tag.encode("latin1"), csum, offset, len(raw)))
        body.extend(raw)
        pad = (4 - (len(raw) % 4)) % 4
        body.extend(b"\x00" * pad)
        offset += len(raw) + pad

    out = bytearray()
    out.extend(struct.pack(">IHHHH", sfnt_ver, num_tables, search_range, entry_sel, range_shift))
    for tag_b, csum, off, length in records:
        out.extend(tag_b)
        out.extend(struct.pack(">III", csum, off, length))
    out.extend(body)

    whole_csum = calc_checksum(bytes(out))
    adj = (0xB1B0AFBA - whole_csum) & 0xFFFFFFFF
    out[head_offset + 8 : head_offset + 12] = struct.pack(">I", adj)
    return bytes(out)


def read_post_glyph_names(post: bytes) -> list[str]:
    num_glyphs = struct.unpack(">H", post[32:34])[0]
    name_idx = struct.unpack(f">{num_glyphs}H", post[34 : 34 + num_glyphs * 2])
    p = 34 + num_glyphs * 2
    extra = []
    while p < len(post):
        length = post[p]
        p += 1
        extra.append(post[p : p + length].decode("latin1", errors="replace"))
        p += length
    return [extra[idx - 258] if idx >= 258 else f"std{idx}" for idx in name_idx]


def build_coverage(gids) -> bytes:
    gids = sorted(set(gids))
    return struct.pack(f">HH{len(gids)}H", 1, len(gids), *gids)


def build_singlepos_fmt1(gids, dx=0, dy=0, xadv=0, lookup_flag=0x0000) -> bytes:
    cov = build_coverage(gids)
    vf = 0
    vals = []
    if dx != 0:
        vf |= 0x0001
        vals.append(dx)
    if dy != 0:
        vf |= 0x0002
        vals.append(dy)
    if xadv != 0:
        vf |= 0x0004
        vals.append(xadv)
    cov_off = 6 + len(vals) * 2
    sub = struct.pack(f">HHH{len(vals)}h", 1, cov_off, vf, *vals) + cov
    return struct.pack(">HHHH", 1, lookup_flag, 1, 8) + sub


def build_chain_ctx_subtable_fmt3(backtrack_covs, input_covs, lookahead_covs, pos_records) -> bytes:
    bt_blobs = [build_coverage(g) for g in backtrack_covs]
    in_blobs = [build_coverage(g) for g in input_covs]
    la_blobs = [build_coverage(g) for g in lookahead_covs]
    hdr_size = (
        2
        + 2 + len(bt_blobs) * 2
        + 2 + len(in_blobs) * 2
        + 2 + len(la_blobs) * 2
        + 2 + len(pos_records) * 4
    )
    cur = hdr_size
    bt_offs, in_offs, la_offs = [], [], []
    for b in bt_blobs:
        bt_offs.append(cur)
        cur += len(b)
    for b in in_blobs:
        in_offs.append(cur)
        cur += len(b)
    for b in la_blobs:
        la_offs.append(cur)
        cur += len(b)

    sub = bytearray(struct.pack(">H", 3))
    sub.extend(struct.pack(f">H{len(bt_offs)}H", len(bt_offs), *bt_offs))
    sub.extend(struct.pack(f">H{len(in_offs)}H", len(in_offs), *in_offs))
    sub.extend(struct.pack(f">H{len(la_offs)}H", len(la_offs), *la_offs))
    sub.extend(struct.pack(">H", len(pos_records)))
    for seq_idx, lk_idx in pos_records:
        sub.extend(struct.pack(">HH", seq_idx, lk_idx))
    for b in bt_blobs + in_blobs + la_blobs:
        sub.extend(b)
    return bytes(sub)


def build_chain_ctx_lookup(subtables: list[bytes], lookup_flag=0x0000) -> bytes:
    hdr_len = 6 + len(subtables) * 2
    cur = hdr_len
    offs = []
    for s in subtables:
        offs.append(cur)
        cur += len(s)
    out = bytearray(struct.pack(f">HHH{len(offs)}H", 8, lookup_flag, len(subtables), *offs))
    for s in subtables:
        out.extend(s)
    return bytes(out)


def build_chain_ctx_fmt3(backtrack_covs, input_covs, lookahead_covs, pos_records, lookup_flag=0x0000) -> bytes:
    return build_chain_ctx_lookup(
        [build_chain_ctx_subtable_fmt3(backtrack_covs, input_covs, lookahead_covs, pos_records)],
        lookup_flag,
    )


def patch_gpos(tables: dict) -> bytes:
    gpos = tables["GPOS"]
    maj, minv, s_off, f_off, l_off = struct.unpack(">HHHHH", gpos[:10])
    assert (maj, minv) == (1, 0), f"Unexpected GPOS version {maj}.{minv}"

    orig_ll = gpos[l_off:]
    orig_lcnt = struct.unpack(">H", orig_ll[:2])[0]
    if orig_lcnt > STOCK_GPOS_LOOKUP_COUNT:
        # Strip previously appended custom lookups back to stock 171 so updates are idempotent.
        prev_loffs = list(struct.unpack(f">{orig_lcnt}H", orig_ll[2 : 2 + orig_lcnt * 2]))
        prev_shift = (orig_lcnt - STOCK_GPOS_LOOKUP_COUNT) * 2
        orig_loffs = [o - prev_shift for o in prev_loffs[:STOCK_GPOS_LOOKUP_COUNT]]
        orig_payload_start = 2 + STOCK_GPOS_LOOKUP_COUNT * 2
        orig_payload = orig_ll[2 + orig_lcnt * 2 : prev_loffs[STOCK_GPOS_LOOKUP_COUNT]]
        orig_lcnt = STOCK_GPOS_LOOKUP_COUNT
    else:
        assert orig_lcnt == STOCK_GPOS_LOOKUP_COUNT, (
            f"Expected stock LPMQ GPOS ({STOCK_GPOS_LOOKUP_COUNT} lookups), got {orig_lcnt}"
        )
        orig_loffs = list(struct.unpack(f">{orig_lcnt}H", orig_ll[2 : 2 + orig_lcnt * 2]))
        orig_payload_start = 2 + orig_lcnt * 2
        orig_payload = orig_ll[orig_payload_start:]

    loca_fmt = struct.unpack(">h", tables["head"][50:52])[0]
    num_glyphs = struct.unpack(">H", tables["maxp"][4:6])[0]
    gnames = read_post_glyph_names(tables["post"])
    gid_of = {n: i for i, n in enumerate(gnames)}

    loca = tables["loca"]
    glyf = tables["glyf"]
    if loca_fmt == 0:
        offs = [o * 2 for o in struct.unpack(f">{num_glyphs + 1}H", loca[: (num_glyphs + 1) * 2])]
    else:
        offs = list(struct.unpack(f">{num_glyphs + 1}I", loca[: (num_glyphs + 1) * 4]))

    num_hm = struct.unpack(">H", tables["hhea"][34:36])[0]
    hmtx = tables["hmtx"]
    advances, bboxes = {}, {}
    last_adv = 0
    for gid in range(num_glyphs):
        adv = struct.unpack(">H", hmtx[gid * 4 : gid * 4 + 2])[0] if gid < num_hm else last_adv
        if gid < num_hm:
            last_adv = adv
        advances[gid] = adv
        s, e = offs[gid], offs[gid + 1]
        bboxes[gid] = None if s == e else struct.unpack(">hhhhh", glyf[s : s + 10])[1:]

    fcnt = struct.unpack(">H", gpos[f_off : f_off + 2])[0]
    features = {}
    for i in range(fcnt):
        rec = f_off + 2 + i * 6
        tag = gpos[rec : rec + 4].decode("latin1")
        fo = f_off + struct.unpack(">H", gpos[rec + 4 : rec + 6])[0]
        lc = struct.unpack(">H", gpos[fo + 2 : fo + 4])[0]
        features[tag] = [
            x for x in struct.unpack(f">{lc}H", gpos[fo + 4 : fo + 4 + lc * 2])
            if x < STOCK_GPOS_LOOKUP_COUNT
        ]

    extra_lookups = []
    kern_add = []

    def add_lookup(blob: bytes, attach_kern: bool = False) -> int:
        idx = orig_lcnt + len(extra_lookups)
        extra_lookups.append(blob)
        if attach_kern:
            kern_add.append(idx)
        return idx

    def add_mark_shift(gids, dx=0, dy=0) -> int:
        return add_lookup(build_singlepos_fmt1(gids, dx=dx, dy=dy, lookup_flag=0x0000), attach_kern=False)

    all_marks = [gid for gid in range(num_glyphs) if advances[gid] == 0 and bboxes[gid] is not None]

    # --- 1. Balanced Tail Clearance via ChainContextPos (IgnoreMarks = 0x0008) ---
    tail_buckets = {
        381: [gid_of[n] for n in ["uniFEEE"] if n in gid_of],
        324: [gid_of[n] for n in ["uniFE86"] if n in gid_of],
        280: [gid_of[n] for n in ["uni0648", "uni0624", "uni0631", "uni0632"] if n in gid_of],
        200: [gid_of[n] for n in ["ra.akhir.setelah.sin", "za.akhir.setelah.sin", "uniFEAE", "uniFEB0"] if n in gid_of],
    }
    all_tails = [g for gs in tail_buckets.values() for g in gs]

    skip_names = {"space", ".notdef", "uni06DD"}
    base_classes = {i: [] for i in range(1, 7)}
    for gid in range(num_glyphs):
        gn = gnames[gid]
        if gn in skip_names or gn.startswith(("uni06D", "uni06E", "uni066", "uni06F", "std")):
            continue
        adv = advances[gid]
        bb = bboxes[gid]
        if adv < 120 or bb is None:
            continue
        rsb = adv - bb[2]
        low = bb[1] < -150
        if low:
            cls = 1 if rsb < 60 else (2 if rsb < 140 else 3)
        else:
            cls = 4 if rsb < 60 else (5 if rsb < 140 else 6)
        base_classes[cls].append(gid)

    c2_rsb = {1: 20, 2: 95, 3: 165, 4: 25, 5: 95, 6: 165}
    delta_lk_cache = {}
    tail_subtables = []
    for ov, t_gids in tail_buckets.items():
        for cls in range(1, 7):
            b_gids = base_classes[cls]
            if not b_gids:
                continue
            rsb = c2_rsb[cls]
            if cls <= 3:
                delta = max(0, ov - rsb + 40)
            elif cls == 4:
                delta = max(0, ov - rsb - 15)
            elif cls == 5:
                delta = max(0, ov - rsb - 40)
            else:
                delta = max(0, ov - rsb - 110)
            if delta <= 0:
                continue
            key = (cls, delta)
            if key not in delta_lk_cache:
                delta_lk_cache[key] = add_lookup(
                    build_singlepos_fmt1(b_gids, xadv=delta, lookup_flag=0x0008),
                    attach_kern=False,
                )
            tail_subtables.append(build_chain_ctx_subtable_fmt3([t_gids], [b_gids], [], [(0, delta_lk_cache[key])]))

    add_lookup(build_chain_ctx_lookup(tail_subtables, lookup_flag=0x0008), attach_kern=True)

    # --- 1b. Below-Mark Bonus Clearance after tail letters (وَالصَّلٰوةِ / حَيٰوةٍ / بِمَعْرُوْفٍ / خَوْفٍ) ---
    g_kasrah = gid_of["uni0650"]
    g_tanwin_k = gid_of["uni064D"]
    g_fathah = gid_of["uni064E"]
    g_tanwin_f = gid_of["uni064B"]
    g_dhammah = gid_of["uni064F"]
    g_tanwin_d = gid_of["uni064C"]
    g_sukun = gid_of["uni0652"]
    g_shaddah = gid_of["uni0651"]
    g_dagger = gid_of["uni0670"]
    g_iqlab = gid_of["uni06E2"]

    high_ink_bases = base_classes[4] + base_classes[5] + base_classes[6]
    lk_below_bonus = add_lookup(build_singlepos_fmt1(high_ink_bases, xadv=195, lookup_flag=0x0000), attach_kern=False)
    below_marks = [g_kasrah, g_tanwin_k]
    below_subs = [
        build_chain_ctx_subtable_fmt3([all_tails], [high_ink_bases], [below_marks], [(0, lk_below_bonus)]),
        build_chain_ctx_subtable_fmt3([all_marks, all_tails], [high_ink_bases], [below_marks], [(0, lk_below_bonus)]),
        build_chain_ctx_subtable_fmt3([all_marks, all_marks, all_tails], [high_ink_bases], [below_marks], [(0, lk_below_bonus)]),
        build_chain_ctx_subtable_fmt3([all_tails], [high_ink_bases], [[g_shaddah], below_marks], [(0, lk_below_bonus)]),
        build_chain_ctx_subtable_fmt3([all_marks, all_tails], [high_ink_bases], [[g_shaddah], below_marks], [(0, lk_below_bonus)]),
    ]
    add_lookup(build_chain_ctx_lookup(below_subs, lookup_flag=0x0000), attach_kern=True)

    # --- 2. Harakat-to-Glyph & Harakat-to-Harakat Collision Fixes ---

    # 2a. الضَّاۤلِّيْنَ & بِمَبْعُوْثِيْنَ: kasrah on narrow base before ya.tengah.naik -> clear ي's right dot
    lk_kasrah_ya_naik = add_mark_shift([g_kasrah], dx=110, dy=-340)
    ya_naik = [gid_of[n] for n in ["ya.tengah.naik"] if n in gid_of]
    narrow_before_ya = [
        gid_of[n]
        for n in ["lam.depan.2", "tsa.tengah.naik", "ta.tengah.naik", "ba.tengah.naik", "nun.tengah.naik"]
        if n in gid_of
    ]
    if ya_naik and narrow_before_ya:
        add_lookup(
            build_chain_ctx_lookup(
                [
                    build_chain_ctx_subtable_fmt3([narrow_before_ya], [[g_kasrah]], [ya_naik], [(0, lk_kasrah_ya_naik)]),
                    build_chain_ctx_subtable_fmt3([[g_shaddah], narrow_before_ya], [[g_kasrah]], [ya_naik], [(0, lk_kasrah_ya_naik)]),
                ],
                lookup_flag=0x0000,
            ),
            attach_kern=True,
        )

    # 2b. الرَّحِيْمِ / مُّسْتَقِيْمٍ: drop kasrah/tanwin-kasrah cleanly below ي's dots & clear of final م's left tail
    lk_kasrah_after_yafef4 = add_mark_shift([g_kasrah, g_tanwin_k], dx=50, dy=-220)
    if "uniFEF4" in gid_of and "uniFEE2" in gid_of:
        add_lookup(
            build_chain_ctx_lookup(
                [
                    build_chain_ctx_subtable_fmt3([[gid_of["uniFEE2"]], [g_sukun], [gid_of["uniFEF4"]]], [[g_kasrah, g_tanwin_k]], [], [(0, lk_kasrah_after_yafef4)]),
                    build_chain_ctx_subtable_fmt3([[gid_of["uniFEE2"]], [gid_of["uniFEF4"]]], [[g_kasrah, g_tanwin_k]], [], [(0, lk_kasrah_after_yafef4)]),
                ],
                lookup_flag=0x0000,
            ),
            attach_kern=True,
        )

    # 2c. فِيْ / الَّتِيْ / اِنِّيْ / فِى (2,048x): kasrah clears tucked final ي / ى sweep
    tucked_ya = [gid_of[n] for n in ["uniFEF2", "uniFEF0"] if n in gid_of]
    if tucked_ya:
        lk_kasrah_tucked_fa = add_mark_shift([g_kasrah], dx=170, dy=-120)
        lk_kasrah_tucked_other = add_mark_shift([g_kasrah], dx=120, dy=-220)
        subs_tucked = []
        if "uniFED3" in gid_of:
            subs_tucked.append(build_chain_ctx_subtable_fmt3([[gid_of["uniFED3"]]], [[g_kasrah]], [tucked_ya], [(0, lk_kasrah_tucked_fa)]))
        other_before_tucked = [
            gid_of[n]
            for n in [
                "uniFE98", "uniFE97", "uniFEE8", "uniFEE7", "uniFEE0", "uniFEDF",
                "uniFE92", "uniFE91", "uniFEA4", "uniFEA3", "uniFEB4", "uniFEB3",
                "uniFEC4", "uniFED4", "uniFED8", "uniFEE4", "uniFEE3", "uniFEEC",
            ]
            if n in gid_of
        ]
        if other_before_tucked:
            subs_tucked.append(build_chain_ctx_subtable_fmt3([other_before_tucked], [[g_kasrah]], [tucked_ya], [(0, lk_kasrah_tucked_other)]))
            subs_tucked.append(build_chain_ctx_subtable_fmt3([[g_shaddah], other_before_tucked], [[g_kasrah]], [tucked_ya], [(0, lk_kasrah_tucked_other)]))
        add_lookup(build_chain_ctx_lookup(subs_tucked, lookup_flag=0x0000), attach_kern=True)

    # 2d. Narrow teeth (بـ / نـ / يـ) before connected alif (uniFE8E): shift BOTH tanwin fathah
    # and single fathah identically so marks clear the tall alif stem (مَكْتُوْبًا, حُوْبًا,
    # ضَرْبًا, اِحْسَانًا, اِهْدِنَا, مُنَادِيًا) while keeping 2-layer Mad Iwad dimming 0px aligned.
    narrow_before_alif = [gid_of[n] for n in ["uniFE91", "uniFEE7", "uniFEF3"] if n in gid_of]
    if narrow_before_alif and "uniFE8E" in gid_of:
        lk_fathah_narrow_alif = add_mark_shift([g_tanwin_f, g_fathah], dx=150, dy=0)
        add_lookup(
            build_chain_ctx_fmt3(
                [narrow_before_alif],
                [[g_tanwin_f, g_fathah]],
                [[gid_of["uniFE8E"]]],
                [(0, lk_fathah_narrow_alif)],
            ),
            attach_kern=True,
        )
    if "uniFEEE" in gid_of and "uniFE91" in gid_of and "uniFE8E" in gid_of:
        lk_fathah_huban = add_mark_shift([g_tanwin_f, g_fathah], dx=140, dy=0)
        add_lookup(
            build_chain_ctx_fmt3(
                [[gid_of["uniFE91"]], [g_sukun], [gid_of["uniFEEE"]]],
                [[g_tanwin_f, g_fathah]],
                [[gid_of["uniFE8E"]]],
                [(0, lk_fathah_huban)],
            ),
            attach_kern=True,
        )

    # 2e. اَلَآ / فَلَآ (177x): fathah on لَ before uniFE82 (آ with tall madd)
    if "uniFEDF" in gid_of and "uniFE82" in gid_of:
        lk_fathah_mad_alif = add_mark_shift([g_fathah], dx=30, dy=200)
        add_lookup(build_chain_ctx_fmt3([[gid_of["uniFEDF"]]], [[g_fathah]], [[gid_of["uniFE82"]]], [(0, lk_fathah_mad_alif)]), attach_kern=True)

    # 2f. قُلُوْبِهِمْ: dhammah on قـ before tall لـ stem
    if "uniFED7" in gid_of and "uniFEE0" in gid_of:
        lk_dhammah_qaf_lam = add_mark_shift([g_dhammah], dx=110, dy=120)
        add_lookup(build_chain_ctx_fmt3([[gid_of["uniFED7"]]], [[g_dhammah]], [[gid_of["uniFEE0"]]], [(0, lk_dhammah_qaf_lam)]), attach_kern=True)

    # 2g. اَمْوَالِهِمْ (34x): kasrah on لِ before هِ merging with هِ's kasrah
    if "uniFEDF" in gid_of and "uniFEEC" in gid_of:
        lk_kasrah_lam_ha = add_mark_shift([g_kasrah], dx=100, dy=130)
        add_lookup(build_chain_ctx_fmt3([[gid_of["uniFEDF"]]], [[g_kasrah]], [[gid_of["uniFEEC"]]], [(0, lk_kasrah_lam_ha)]), attach_kern=True)

    # 2h. الْبُيُوْتَ (29x): two colliding dhammahs (بُيُ)
    if "ba.tengah.gigi.naik" in gid_of and "uniFEF4" in gid_of:
        lk_dhammah_bu_yu = add_mark_shift([g_dhammah], dx=110, dy=180)
        add_lookup(
            build_chain_ctx_fmt3([[gid_of["ba.tengah.gigi.naik"]]], [[g_dhammah]], [[gid_of["uniFEF4"]], [g_dhammah]], [(0, lk_dhammah_bu_yu)]),
            attach_kern=True,
        )

    # 2i. اٰلَافٍ (36x): fathah on لَ after اٰ hitting dagger alif
    if "uni0627" in gid_of and "uniFEDF" in gid_of:
        lk_fathah_after_alif_dagger = add_mark_shift([g_fathah], dx=-170, dy=0)
        add_lookup(
            build_chain_ctx_fmt3([[gid_of["uniFEDF"]], [g_dagger], [gid_of["uni0627"]]], [[g_fathah]], [], [(0, lk_fathah_after_alif_dagger)]),
            attach_kern=True,
        )

    # 2j. Mad wave (ۤ uni06E4) on connected alif clearing tall preceding fathah or shaddah+fathah
    # (غَاۤىِٕبِيْنَ, وَقِثَّاۤىِٕهَا, بَنَّاۤءٍ, شُرَكَاۤءَكُمُ, قَاۤىِٕمُوْنَ, فَاۤءَتْ)
    g_madd = gid_of.get("uni06E4")
    g_shaddah_f = gid_of.get("uniFC60")
    conn_alifs = [gid_of[n] for n in ["uniFE8E", "alif.setelah.kaf"] if n in gid_of]
    tall_fathah_before_madd = [
        gid_of[n]
        for n in ["gain.depan.2", "kaf.ketemu.alif", "uniFED3", "uniFED7", "uniFED8"]
        if n in gid_of
    ]
    if g_madd is not None and conn_alifs:
        lk_madd_clear = add_mark_shift([g_madd], dx=-110, dy=220)
        madd_subs = []
        if tall_fathah_before_madd:
            madd_subs.append(
                build_chain_ctx_subtable_fmt3(
                    [conn_alifs, [g_fathah], tall_fathah_before_madd],
                    [[g_madd]],
                    [],
                    [(0, lk_madd_clear)],
                )
            )
        if g_shaddah_f is not None:
            madd_subs.append(
                build_chain_ctx_subtable_fmt3(
                    [conn_alifs, [g_shaddah_f]],
                    [[g_madd]],
                    [],
                    [(0, lk_madd_clear)],
                )
            )
        if madd_subs:
            add_lookup(build_chain_ctx_lookup(madd_subs, lookup_flag=0x0000), attach_kern=True)

    # 2k. fatri.madwajib.2 clearing preceding fathah on نَشٰۤؤُا (11:87) & تَحٰۤضُّوْنَ (89:18)
    g_fatri_mad = gid_of.get("fatri.madwajib.2")
    fatri_tight_bases = [
        gid_of[n] for n in ["syin.tengah.setelah.ba", "kha.didahului.lam"] if n in gid_of
    ]
    if g_fatri_mad is not None and fatri_tight_bases:
        lk_fatri_clear = add_mark_shift([g_fatri_mad], dx=-240, dy=0)
        add_lookup(
            build_chain_ctx_fmt3([fatri_tight_bases], [[g_fatri_mad]], [], [(0, lk_fatri_clear)]),
            attach_kern=True,
        )

    # --- 3. Iqlab Small Mim (ۢ U+06E2) Clearance (106 -> 0 overlaps across all 215 Quran words) ---
    lk_iqlab_sukun = add_mark_shift([g_iqlab], dx=-50, dy=520)
    add_lookup(build_chain_ctx_fmt3([[g_sukun]], [[g_iqlab]], [], [(0, lk_iqlab_sukun)]), attach_kern=True)

    shaddah_tanwin = [gid_of[n] for n in ["uniFC5E", "uniFC5F", "tasydidfathatan"] if n in gid_of]
    if shaddah_tanwin:
        lk_iqlab_shaddah_tanwin = add_mark_shift([g_iqlab], dx=-195, dy=210)
        add_lookup(build_chain_ctx_fmt3([shaddah_tanwin], [[g_iqlab]], [], [(0, lk_iqlab_shaddah_tanwin)]), attach_kern=True)

    lk_iqlab_tanwin = add_mark_shift([g_iqlab], dx=-280, dy=150)
    add_lookup(build_chain_ctx_fmt3([[g_tanwin_f, g_tanwin_d, g_tanwin_k]], [[g_iqlab]], [], [(0, lk_iqlab_tanwin)]), attach_kern=True)

    final_nun = [gid_of[n] for n in ["uniFEE6", "uni0646"] if n in gid_of]
    if final_nun:
        lk_iqlab_final_nun = add_mark_shift([g_iqlab], dx=-180, dy=-380)
        add_lookup(build_chain_ctx_fmt3([[g_sukun], final_nun], [[g_iqlab]], [], [(0, lk_iqlab_final_nun)]), attach_kern=True)

    # --- 4. Tanwin-to-Single-Vowel Anchor Alignment (0px drift for Guided Mode Mad Iwad / Idgham dimming) ---
    # Stock LPMQ places uni064B differently from uni064E on final connected ر/ز (uniFEAE/uniFEB0,
    # e.g. 13:3 وَاَنْهٰرًا, اَجْرًا, حَاجِزًا: dx=-200, dy=+300) and medial ب (uniFE92, e.g. جُنُبًا: dx=-100),
    # and shifts uni064C on ة after اَ (امْرَاَةٌ: dx=-201). Align them so Layer 2 single-vowel overlays
    # land with 0px error on every tanwin word in the Quran.
    final_ra_za = [gid_of[n] for n in ["uniFEAE", "uniFEB0"] if n in gid_of]
    if final_ra_za and "uni0627" in gid_of:
        lk_tanwin_ra_za = add_mark_shift([g_tanwin_f], dx=200, dy=-300)
        add_lookup(
            build_chain_ctx_fmt3([final_ra_za], [[g_tanwin_f]], [[gid_of["uni0627"]]], [(0, lk_tanwin_ra_za)]),
            attach_kern=True,
        )

    if "uniFE92" in gid_of:
        lk_tanwin_ba_med = add_mark_shift([g_tanwin_f], dx=100, dy=0)
        add_lookup(build_chain_ctx_fmt3([[gid_of["uniFE92"]]], [[g_tanwin_f]], [], [(0, lk_tanwin_ba_med)]), attach_kern=True)

    if "uni0629" in gid_of and "uni0627" in gid_of:
        lk_tanwin_ta_imraah = add_mark_shift([g_tanwin_d], dx=201, dy=0)
        add_lookup(
            build_chain_ctx_fmt3(
                [[gid_of["uni0629"]], [g_fathah], [gid_of["uni0627"]]],
                [[g_tanwin_d]],
                [],
                [(0, lk_tanwin_ta_imraah)],
            ),
            attach_kern=True,
        )

    # --- 5. Fix broken stock GPOS detachment on za.naik/ro.naik + ya.setelah.ra + final ر/ز ---
    # In `الْخِنْزِيْرِ` (2:173, 5:3, 16:115) and `خِنْزِيْرٍ` (6:145), stock LPMQ shifts `za.naik`
    # left by (-300, xAdv -300) and raises `ya.setelah.ra` (+200, xAdv -166) and `uniFEAE` (+200),
    # propagating +200 up into `za.naik`, ripping `ز` off `نْ` (`nun.tengah.naik`), and slamming
    # `ز`'s tail into `يْ`'s two dots. Neutralizing those offsets restores `za.naik` to `@0,0+980`
    # and its kasrah to `@500,-700` (identical to `تَنْزِيْلُ`), with clean `زِيْرِ` separation.
    naik_ra_za = [gid_of[n] for n in ["za.naik", "ro.naik"] if n in gid_of]
    if naik_ra_za and "ya.setelah.ra" in gid_of and final_ra_za:
        g_ya_ra = gid_of["ya.setelah.ra"]
        lk_fix_naik_za = add_lookup(
            build_singlepos_fmt1(naik_ra_za, dx=300, dy=0, xadv=300, lookup_flag=0x0008),
            attach_kern=False,
        )
        lk_fix_naik_ya = add_lookup(
            build_singlepos_fmt1([g_ya_ra], dx=0, dy=-200, xadv=166, lookup_flag=0x0008),
            attach_kern=False,
        )
        lk_fix_naik_ra = add_lookup(
            build_singlepos_fmt1(final_ra_za, dx=0, dy=-200, xadv=0, lookup_flag=0x0008),
            attach_kern=False,
        )
        add_lookup(
            build_chain_ctx_fmt3(
                [],
                [naik_ra_za, [g_ya_ra], final_ra_za],
                [],
                [(0, lk_fix_naik_za), (1, lk_fix_naik_ya), (2, lk_fix_naik_ra)],
                lookup_flag=0x0008,
            ),
            attach_kern=True,
        )

    # --- Assemble GPOS ---
    new_lcnt = orig_lcnt + len(extra_lookups)
    assert new_lcnt == PATCHED_GPOS_LOOKUP_COUNT, (
        f"Expected {PATCHED_GPOS_LOOKUP_COUNT} lookups, built {new_lcnt}"
    )
    shift = len(extra_lookups) * 2
    new_loffs = [o + shift for o in orig_loffs]
    cur_off = orig_payload_start + shift + len(orig_payload)
    for blob in extra_lookups:
        new_loffs.append(cur_off)
        cur_off += len(blob)
    assert cur_off < 65535, f"GPOS LookupList offset overflow: {cur_off}"

    new_ll = bytearray(struct.pack(">H", new_lcnt))
    for o in new_loffs:
        new_ll.extend(struct.pack(">H", o))
    new_ll.extend(orig_payload)
    for blob in extra_lookups:
        new_ll.extend(blob)

    features["kern"] = sorted(set(features["kern"] + kern_add))
    script_list = gpos[s_off:f_off]
    sorted_tags = sorted(features.keys())
    feat_hdr_len = 2 + len(sorted_tags) * 6
    pos = feat_hdr_len
    foffs, ftables = [], []
    for tag in sorted_tags:
        ls = sorted(features[tag])
        ft = struct.pack(f">HH{len(ls)}H", 0, len(ls), *ls)
        foffs.append(pos)
        ftables.append(ft)
        pos += len(ft)

    feat_list = bytearray(struct.pack(">H", len(sorted_tags)))
    for tag, fo in zip(sorted_tags, foffs):
        feat_list.extend(tag.encode("latin1"))
        feat_list.extend(struct.pack(">H", fo))
    for ft in ftables:
        feat_list.extend(ft)

    new_s_off = 10
    new_f_off = new_s_off + len(script_list)
    new_l_off = new_f_off + len(feat_list)
    assert new_l_off < 65535
    return (
        struct.pack(">HHHHH", maj, minv, new_s_off, new_f_off, new_l_off)
        + script_list
        + bytes(feat_list)
        + bytes(new_ll)
    )


def main():
    if len(sys.argv) != 3:
        print(f"Usage: {sys.argv[0]} <input.ttf> <output.ttf>")
        sys.exit(1)
    in_path, out_path = sys.argv[1], sys.argv[2]
    with open(in_path, "rb") as f:
        data = f.read()
    sfnt_ver, tables = parse_ttf(data)
    old_len = len(tables["GPOS"])
    tables["GPOS"] = patch_gpos(tables)
    out_data = build_ttf(sfnt_ver, tables)
    with open(out_path, "wb") as f:
        f.write(out_data)
    print(
        f"Patched GPOS written to {out_path} "
        f"(GPOS {old_len} -> {len(tables['GPOS'])} bytes, total {len(data)} -> {len(out_data)} bytes)"
    )


if __name__ == "__main__":
    main()
