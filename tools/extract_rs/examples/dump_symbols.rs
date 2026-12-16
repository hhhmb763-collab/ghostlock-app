//! Dump recovered kallsyms as `offset name` lines sorted by offset, so
//! struct geometry for a no-BTF kernel can be derived from disassembly.
//!
//! usage: cargo run --release --example dump_symbols -- <boot.img>

use std::path::Path;

use lsprivilege_extract::boot::BootImage;
use lsprivilege_extract::derive::relative_symbols;
use lsprivilege_extract::kallsyms;
use lsprivilege_extract::kallsyms_finder;

fn main() {
    let boot_path = std::env::args().nth(1).unwrap_or_default();
    let boot = BootImage::load(Path::new(&boot_path)).expect("load boot");
    let btf_at = boot.embedded_btf_at();
    let pair = btf_at.as_ref().map(|(o, b)| (*o, b.len()));
    let ks = kallsyms_finder::recover(&boot.kernel, pair).expect("kallsyms");
    let base = kallsyms::unique(&ks.symbols, "_text")
        .or_else(|| kallsyms::unique(&ks.symbols, "_head"))
        .expect("base");
    let (rel, _) = relative_symbols(&ks.symbols, base);
    let mut rows: Vec<(u64, String)> = Vec::new();
    for (name, offsets) in &rel {
        for off in offsets {
            rows.push((*off, name.clone()));
        }
    }
    rows.sort();
    for (off, name) in rows {
        println!("{off:x} {name}");
    }
}
