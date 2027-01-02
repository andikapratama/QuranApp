#!/usr/bin/env python3
"""Split LPMQ Isep Misbah stacked ligatures into 6 independent OpenType Stylistic Sets.

Reads stock `lpmq_isep_misbah.ttf` and reorganizes ONLY its GSUB table so that the 6
beginner-visible stacked/contextual ligature groups can be toggled independently via
standard OpenType `ss05`..`ss10` features while keeping all mark ligatures (`shaddah+harakah`,
madd marks, etc.) and subtle non-stacked cursive shaping active in `liga`:

  ss05: Double Mim (مم -> uniFCD1)
  ss06: Letter stacked over ج / ح / خ (الْحَمْدُ, بِحَمْدِ, تَجْرِيْ, يَخْرُجُ, مُحَمَّدٌ, نَحْنُ)
  ss07: ج / ح / خ lifted before medial م (الرَّحْمٰنِ, جَمِيْعًا, حَمِيْمٍ)
  ss08: Tucked final ي / ى (فِيْ, عَلٰى, اِلٰى, بَنِيْ, مَتٰى)
  ss09: Special word ligatures (لِلّٰهِ, اَللّٰهُمَّ, فَلِلّٰهِ, فَكُلَا)
  ss10: Crossed Lam-Alif (لَا, اِلَّا, وَلَا, كَلَّا)

Why all Stage-4 `calt` lookups move into `liga` (Stage 5) alongside `ss05`..`ss10`:
HarfBuzz's Arabic shaper runs `calt` in an earlier pause stage than `liga` and `ss01`..`ss20`.
Placing the remaining default-ON contextual lookups in `liga` and aliasing the original Stage-5
`liga` lookups (L3, L4, L5, L6, L12, L31) at indices > 105 preserves the exact stock LPMQ
Stage-4 -> Stage-5 execution order across all 21,625 unique words (6,236 verses) of the Quran
with 0 diffs when ss05..ss10 are all enabled.
"""

import struct
import sys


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


def read_coverage(buf: bytes, off: int):
    fmt = struct.unpack(">H", buf[off : off + 2])[0]
    if fmt == 1:
        cnt = struct.unpack(">H", buf[off + 2 : off + 4])[0]
        return list(struct.unpack(f">{cnt}H", buf[off + 4 : off + 4 + cnt * 2]))
    if fmt == 2:
        cnt = struct.unpack(">H", buf[off + 2 : off + 4])[0]
        out = []
        for i in range(cnt):
            s, e, _ = struct.unpack(">HHH", buf[off + 4 + i * 6 : off + 10 + i * 6])
            out.extend(range(s, e + 1))
        return out
    raise ValueError(f"Unsupported Coverage format {fmt}")


def build_single_ligature_lookup(lookup_flag: int, first_gid: int, lig_gid: int, components: list[int]) -> bytes:
    cov = struct.pack(">HHH", 1, 1, first_gid)
    lig = struct.pack(f">HH{len(components)}H", lig_gid, len(components) + 1, *components)
    lig_set = struct.pack(">HH", 1, 4) + lig
    sub = struct.pack(">HHHH", 1, 8, 1, 8 + len(cov)) + cov + lig_set
    return struct.pack(">HHHH", 4, lookup_flag, 1, 8) + sub


def build_cov_fmt1(gids: list[int]) -> bytes:
    gids = sorted(gids)
    return struct.pack(f">HH{len(gids)}H", 1, len(gids), *gids)


def build_multiple_subst_lookup(lookup_flag: int, mappings: list[tuple[int, list[int]]]) -> bytes:
    mappings = sorted(mappings, key=lambda x: x[0])
    cov = build_cov_fmt1([m[0] for m in mappings])
    seq_blobs = [struct.pack(f">H{len(subs)}H", len(subs), *subs) for _, subs in mappings]
    hdr_len = 6 + 2 * len(mappings)
    cov_off = hdr_len
    pos = cov_off + len(cov)
    seq_offs = []
    for blob in seq_blobs:
        seq_offs.append(pos)
        pos += len(blob)
    sub = struct.pack(f">HHH{len(mappings)}H", 1, cov_off, len(mappings), *seq_offs) + cov + b"".join(seq_blobs)
    return struct.pack(">HHHH", 2, lookup_flag, 1, 8) + sub


def build_chain_ctx_fmt3_lookup(
    lookup_flag: int,
    backtrack_gids: list[int],
    input_gids: list[int],
    subst_lookup_idx: int,
) -> bytes:
    bt_cov = build_cov_fmt1(backtrack_gids)
    in_cov = build_cov_fmt1(input_gids)
    bt_off = 18
    in_off = 18 + len(bt_cov)
    sub = struct.pack(">HHHHHHHHH", 3, 1, bt_off, 1, in_off, 0, 1, 0, subst_lookup_idx) + bt_cov + in_cov
    return struct.pack(">HHHH", 6, lookup_flag, 1, 8) + sub


def append_unstacked_ya_clearance_lookups(gsub: bytes, gnames: list[str]) -> bytes:
    """Append post-ss08 liga lookups (123..126) inserting short baseline connectors before
    unstacked final ي/ى (uniFEF2/uniFEF0) after below-dotted ب/ي (uniFE91/uniFE92/uniFEF3/uniFEF4)
    so their dots never collide with the swooping belly of final ي/ى when ss08=0.
    Zero effect when ss08=1 because ss08 lookups (45..109) already substitute those pairs first."""
    ver_major, ver_minor, script_off, feat_off, lookup_off = struct.unpack(">HHHHH", gsub[:10])
    fcnt = struct.unpack(">H", gsub[feat_off : feat_off + 2])[0]
    lcnt = struct.unpack(">H", gsub[lookup_off : lookup_off + 2])[0]
    if fcnt == 16 and lcnt == 127:
        return gsub
    assert fcnt == 16 and lcnt == 123, f"Expected 16 features / 123 lookups, got ({fcnt}, {lcnt})"

    gid_of = {name: idx for idx, name in enumerate(gnames)}
    short_tatweel = gid_of["uni0640.pendek"]
    ba_gids = [gid_of["uniFE91"], gid_of["uniFE92"]]
    ya_init_med_gids = [gid_of["uniFEF3"], gid_of["uniFEF4"]]
    final_ya_gids = [gid_of["uniFEF0"], gid_of["uniFEF2"]]

    features = {}
    for i in range(fcnt):
        rec = feat_off + 2 + i * 6
        tag = gsub[rec : rec + 4].decode("latin1")
        fo = feat_off + struct.unpack(">H", gsub[rec + 4 : rec + 6])[0]
        lc = struct.unpack(">H", gsub[fo + 2 : fo + 4])[0]
        features[tag] = list(struct.unpack(f">{lc}H", gsub[fo + 4 : fo + 4 + lc * 2]))

    orig_ll = gsub[lookup_off:]
    orig_loffs = list(struct.unpack(f">{lcnt}H", orig_ll[2 : 2 + lcnt * 2]))
    orig_payload_start = 2 + lcnt * 2
    orig_payload = orig_ll[orig_payload_start:]

    l123 = build_multiple_subst_lookup(
        0x0008,
        [(g, [short_tatweel, g]) for g in final_ya_gids],
    )
    l124 = build_chain_ctx_fmt3_lookup(0x0008, ba_gids, final_ya_gids, 123)
    l125 = build_multiple_subst_lookup(
        0x0008,
        [(g, [short_tatweel, short_tatweel, g]) for g in final_ya_gids],
    )
    l126 = build_chain_ctx_fmt3_lookup(0x0008, ya_init_med_gids, final_ya_gids, 125)

    new_lcnt = 127
    new_payload_start = 2 + new_lcnt * 2
    shift = new_payload_start - orig_payload_start
    new_loffs = [o + shift for o in orig_loffs]
    pos = new_payload_start + len(orig_payload)
    for blob in (l123, l124, l125, l126):
        new_loffs.append(pos)
        pos += len(blob)
    assert pos < 65536, "LookupList offset overflow"

    lookup_list = bytearray(struct.pack(">H", new_lcnt))
    for lo in new_loffs:
        lookup_list.extend(struct.pack(">H", lo))
    lookup_list.extend(orig_payload)
    lookup_list.extend(l123 + l124 + l125 + l126)

    features["liga"] = sorted(set(features["liga"] + [124, 126]))

    script_list = gsub[script_off:feat_off]
    sorted_tags = sorted(features.keys())
    feat_header_len = 2 + len(sorted_tags) * 6
    feat_tables, feat_offs, fpos = [], [], feat_header_len
    for tag in sorted_tags:
        ls = sorted(features[tag])
        ft = struct.pack(f">HH{len(ls)}H", 0, len(ls), *ls)
        feat_offs.append(fpos)
        feat_tables.append(ft)
        fpos += len(ft)
    feat_list = bytearray(struct.pack(">H", len(sorted_tags)))
    for tag, fo in zip(sorted_tags, feat_offs):
        feat_list.extend(tag.encode("latin1"))
        feat_list.extend(struct.pack(">H", fo))
    for ft in feat_tables:
        feat_list.extend(ft)

    new_script_off = 10
    new_feat_off = new_script_off + len(script_list)
    new_lookup_off = new_feat_off + len(feat_list)
    return (
        struct.pack(">HHHHH", ver_major, ver_minor, new_script_off, new_feat_off, new_lookup_off)
        + script_list
        + bytes(feat_list)
        + bytes(lookup_list)
    )


def patch_gsub(gsub: bytes, gnames: list[str]) -> bytes:
    ver_major, ver_minor, _, feat_off, lookup_off = struct.unpack(">HHHHH", gsub[:10])
    assert (ver_major, ver_minor) == (1, 0), f"Unexpected GSUB version {ver_major}.{ver_minor}"

    fcnt = struct.unpack(">H", gsub[feat_off : feat_off + 2])[0]
    lcnt = struct.unpack(">H", gsub[lookup_off : lookup_off + 2])[0]
    if fcnt == 16 and lcnt == 127:
        print("Font is already patched with ss05..ss10 + unstacked ya clearance; skipping.")
        return gsub
    if fcnt == 16 and lcnt == 123:
        print("Upgrading ss05..ss10 font with unstacked ba/ya+ya clearance lookups...")
        return append_unstacked_ya_clearance_lookups(gsub, gnames)
    assert fcnt == 11 and lcnt == 108, f"Expected stock LPMQ (11 features, 108 lookups), got ({fcnt}, {lcnt})"

    # Read existing FeatureList
    features = {}
    for i in range(fcnt):
        rec = feat_off + 2 + i * 6
        tag = gsub[rec : rec + 4].decode("latin1")
        fo = feat_off + struct.unpack(">H", gsub[rec + 4 : rec + 6])[0]
        lc = struct.unpack(">H", gsub[fo + 2 : fo + 4])[0]
        features[tag] = list(struct.unpack(f">{lc}H", gsub[fo + 4 : fo + 4 + lc * 2]))

    orig_ll = gsub[lookup_off:]
    orig_loffs = list(struct.unpack(f">{lcnt}H", orig_ll[2 : 2 + lcnt * 2]))
    orig_payload_start = 2 + lcnt * 2
    assert min(orig_loffs) == orig_payload_start
    orig_payload = bytearray(orig_ll[orig_payload_start:])

    # --- 1. Parse L6 (uniFEE3+uniFEE4->uniFCD1 vs uniFEDC+lam+alif->_1124) ---
    l6_off = orig_loffs[6]
    l6_type, l6_flag, l6_sc = struct.unpack(">HHH", orig_ll[l6_off : l6_off + 6])
    assert l6_type == 4 and l6_sc == 1
    l6_sub_off = l6_off + struct.unpack(">H", orig_ll[l6_off + 6 : l6_off + 8])[0]
    l6_cov = read_coverage(orig_ll, l6_sub_off + struct.unpack(">H", orig_ll[l6_sub_off + 2 : l6_sub_off + 4])[0])
    l6_lsc = struct.unpack(">H", orig_ll[l6_sub_off + 4 : l6_sub_off + 6])[0]
    l6_lsoffs = struct.unpack(f">{l6_lsc}H", orig_ll[l6_sub_off + 6 : l6_sub_off + 6 + l6_lsc * 2])
    mim_entry = None
    kalla_entry = None
    for fg, lso in zip(l6_cov, l6_lsoffs):
        abs_lso = l6_sub_off + lso
        lc = struct.unpack(">H", orig_ll[abs_lso : abs_lso + 2])[0]
        loffs = struct.unpack(f">{lc}H", orig_ll[abs_lso + 2 : abs_lso + 2 + lc * 2])
        for lo in loffs:
            abs_lo = abs_lso + lo
            lg, cc = struct.unpack(">HH", orig_ll[abs_lo : abs_lo + 4])
            comps = list(struct.unpack(f">{cc - 1}H", orig_ll[abs_lo + 4 : abs_lo + 4 + (cc - 1) * 2]))
            if gnames[lg] == "uniFCD1":
                mim_entry = (fg, lg, comps)
            elif gnames[lg] == "_1124":
                kalla_entry = (fg, lg, comps)
            else:
                raise ValueError(f"Unexpected ligature in L6: {gnames[lg]}")
    assert mim_entry is not None and kalla_entry is not None

    # --- 2. Split L18 (8 subtables -> 0..5 in L18 [ss06], 6..7 in L108 [ss07]) ---
    l18_off = orig_loffs[18]
    l18_type, l18_flag, l18_sc = struct.unpack(">HHH", orig_ll[l18_off : l18_off + 6])
    assert l18_type == 6 and l18_sc == 8
    l18_soffs = struct.unpack(">8H", orig_ll[l18_off + 6 : l18_off + 22])
    orig_payload[(l18_off - orig_payload_start) + 4 : (l18_off - orig_payload_start) + 6] = struct.pack(">H", 6)
    l18_sub6_in_payload = (l18_off + l18_soffs[6]) - orig_payload_start
    l18_sub7_in_payload = (l18_off + l18_soffs[7]) - orig_payload_start

    # --- 3. Split L80 (2 subtables -> 0 in L80 [default], 1 in L109 [ss08]) ---
    l80_off = orig_loffs[80]
    l80_type, l80_flag, l80_sc = struct.unpack(">HHH", orig_ll[l80_off : l80_off + 6])
    assert l80_type == 6 and l80_sc == 2
    l80_soffs = struct.unpack(">2H", orig_ll[l80_off + 6 : l80_off + 10])
    orig_payload[(l80_off - orig_payload_start) + 4 : (l80_off - orig_payload_start) + 6] = struct.pack(">H", 1)
    l80_sub1_in_payload = (l80_off + l80_soffs[1]) - orig_payload_start

    # --- 4. Rebuild LookupList (123 lookups) ---
    # 0..107: original lookups (L18 & L80 shrunk in place; L3/L4/L5/L12/L31/L97..107 kept intact for internal refs)
    # 108: L18 subtables 6..7 (ss07: jim/ha/kha + medial mim)
    # 109: L80 subtable 1 (ss08: sin/syin + final ya)
    # 110..122: Stage-5 liga lookups executed strictly AFTER 14..105 in original order:
    #   110 = L3   (ss09: uniFDF2)
    #   111 = L4   (ss09: allahumma)
    #   112 = L5   (liga: shaddah+harakah / fathah+madd)
    #   113 = L6a  (ss05: uniFEE3+uniFEE4 -> uniFCD1)
    #   114 = L6b  (ss09: uniFEDC+lam+alif -> _1124)
    #   115 = L12  (liga: tasydidfatri+madd)
    #   116 = L31  (ss09: falillahi)
    #   117..122 = L97, L100, L102, L104, L106, L107 (liga tail)
    new_lcnt = 123
    header_array_end = 2 + new_lcnt * 2  # 248
    l108_off = header_array_end          # 248 (10 bytes: L18 sub 6..7)
    l109_off = l108_off + 10             # 258 (8 bytes:  L80 sub 1)
    new_payload_start = l109_off + 8     # 266
    shift = new_payload_start - orig_payload_start

    l108_hdr = struct.pack(
        ">HHHHH",
        l18_type,
        l18_flag,
        2,
        (new_payload_start + l18_sub6_in_payload) - l108_off,
        (new_payload_start + l18_sub7_in_payload) - l108_off,
    )
    l109_hdr = struct.pack(
        ">HHHH",
        l80_type,
        l80_flag,
        1,
        (new_payload_start + l80_sub1_in_payload) - l109_off,
    )

    new_l6a_mim_blob = build_single_ligature_lookup(l6_flag, *mim_entry)
    new_l6b_kalla_blob = build_single_ligature_lookup(l6_flag, *kalla_entry)

    l113_mim_off = new_payload_start + len(orig_payload)
    l114_kalla_off = l113_mim_off + len(new_l6a_mim_blob)
    assert l114_kalla_off + len(new_l6b_kalla_blob) < 65536, "LookupList offset overflow"

    new_loffs = [o + shift for o in orig_loffs]
    new_loffs.extend([
        l108_off,                # 108: L18 sub 6..7 (ss07)
        l109_off,                # 109: L80 sub 1    (ss08)
        orig_loffs[3] + shift,   # 110: alias L3     (ss09)
        orig_loffs[4] + shift,   # 111: alias L4     (ss09)
        orig_loffs[5] + shift,   # 112: alias L5     (liga)
        l113_mim_off,            # 113: L6a mim      (ss05)
        l114_kalla_off,          # 114: L6b kalla    (ss09)
        orig_loffs[12] + shift,  # 115: alias L12    (liga)
        orig_loffs[31] + shift,  # 116: alias L31    (ss09)
        orig_loffs[97] + shift,  # 117: alias L97    (liga)
        orig_loffs[100] + shift, # 118: alias L100   (liga)
        orig_loffs[102] + shift, # 119: alias L102   (liga)
        orig_loffs[104] + shift, # 120: alias L104   (liga)
        orig_loffs[106] + shift, # 121: alias L106   (liga)
        orig_loffs[107] + shift, # 122: alias L107   (liga)
    ])
    assert len(new_loffs) == new_lcnt

    lookup_list = bytearray()
    lookup_list.extend(struct.pack(">H", new_lcnt))
    for lo in new_loffs:
        lookup_list.extend(struct.pack(">H", lo))
    lookup_list.extend(l108_hdr)
    lookup_list.extend(l109_hdr)
    lookup_list.extend(orig_payload)
    lookup_list.extend(new_l6a_mim_blob)
    lookup_list.extend(new_l6b_kalla_blob)

    # --- 5. Assign lookups to features ---
    moved_out_of_calt = {18, 45, 47, 50, 54, 58, 59, 61, 63, 68, 70, 72, 75, 77, 91}
    remaining_calt = [x for x in features["calt"] if x not in moved_out_of_calt]

    del features["calt"]
    features["liga"] = sorted(set(remaining_calt + [112, 115, 117, 118, 119, 120, 121, 122]))
    features["ss05"] = [113]
    features["ss06"] = [18]
    features["ss07"] = [108]
    features["ss08"] = [45, 47, 54, 58, 59, 68, 70, 72, 75, 77, 91, 109]
    features["ss09"] = [61, 110, 111, 114, 116]
    features["ss10"] = [50, 63]

    # --- 6. Serialize ScriptList & FeatureList ---
    sorted_tags = sorted(features.keys())
    all_feat_indices = list(range(len(sorted_tags)))
    lang_sys = struct.pack(
        f">HHH{len(all_feat_indices)}H", 0, 0xFFFF, len(all_feat_indices), *all_feat_indices
    )
    script_table = struct.pack(">HH", 4, 0) + lang_sys
    script_list = struct.pack(">H4sH", 1, b"arab", 8) + script_table

    feat_header_len = 2 + len(sorted_tags) * 6
    feat_tables = []
    feat_offs = []
    pos = feat_header_len
    for tag in sorted_tags:
        ls = sorted(features[tag])
        ft = struct.pack(f">HH{len(ls)}H", 0, len(ls), *ls)
        feat_offs.append(pos)
        feat_tables.append(ft)
        pos += len(ft)
    feat_list = bytearray()
    feat_list.extend(struct.pack(">H", len(sorted_tags)))
    for tag, fo in zip(sorted_tags, feat_offs):
        feat_list.extend(tag.encode("latin1"))
        feat_list.extend(struct.pack(">H", fo))
    for ft in feat_tables:
        feat_list.extend(ft)

    # --- 7. Assemble GSUB ---
    new_script_off = 10
    new_feat_off = new_script_off + len(script_list)
    new_lookup_off = new_feat_off + len(feat_list)
    assert new_lookup_off < 65536

    patched_123 = (
        struct.pack(">HHHHH", 1, 0, new_script_off, new_feat_off, new_lookup_off)
        + script_list
        + bytes(feat_list)
        + bytes(lookup_list)
    )
    return append_unstacked_ya_clearance_lookups(patched_123, gnames)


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


def main():
    if len(sys.argv) != 3:
        print(f"Usage: {sys.argv[0]} <input.ttf> <output.ttf>")
        sys.exit(1)
    in_path, out_path = sys.argv[1], sys.argv[2]
    with open(in_path, "rb") as f:
        data = f.read()
    sfnt_ver, tables = parse_ttf(data)
    gnames = read_post_glyph_names(tables["post"])
    tables["GSUB"] = patch_gsub(tables["GSUB"], gnames)
    out_data = build_ttf(sfnt_ver, tables)
    with open(out_path, "wb") as f:
        f.write(out_data)
    print(f"Patched font written to {out_path} ({len(data)} -> {len(out_data)} bytes)")


if __name__ == "__main__":
    main()
