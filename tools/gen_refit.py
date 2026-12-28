"""4.2.1: секции куполов и новые цены, скафандры со своей формой."""
exec(open("tools/gen_cargo.py").read())
exec(open("tools/gen_suits.py").read(), {"__name__": "suits"})
SEC = ["................", ".kkkkkkkkkkkkkk.", ".khhhhhhhhhhhhk.", ".khggghggghgglk.", ".khgwghgwghgwlk.", ".khggghggghgglk.", ".khhhhhhhhhhhlk.", ".kddddddddddddk.", ".khhhhhhhhhhhhk.", ".khggghggghgglk.", ".khgwghgwghgwlk.", ".khggghggghgglk.", ".khhhhhhhhhhhlk.", ".kyKyKyKyKyKyKk.", ".kkkkkkkkkkkkkk.", "................"]
art("hull_section", SEC, {"k": "1d1a24", "h": "6a6875", "l": "504d5b", "g": "7cc8e8", "w": "e4fbff", "d": "2b2834", "y": "f0a830", "K": "2b2834"}); art("tungsten_section", SEC, {"k": "1c2028", "h": "98a6b2", "l": "6a7886", "g": "c08848", "w": "ffe0b0", "d": "434a55", "y": "ff9a48", "K": "2c3038"})
shaped("hull_section", ["GTG", "IRI", "GTG"], {"G": "hull_glass", "T": "titanium_block", "I": "minecraft:iron_block", "R": "titanium_rod"})
shaped("tungsten_section", ["GBG", "BPB", "GBG"], {"G": "tungsten_glass", "B": "tungsten_block", "P": "bismuth_ingot"})
shaped("dome_kit", ["SPS", "SFS", "DBO"], {"S": "hull_section", "P": "solar_panel", "F": "machine_frame", "D": "pressure_door", "B": "battery_bank", "O": "oxygen_generator"})
shaped("vault_kit", ["SCS", "WKW", "SRS"], {"S": "tungsten_section", "C": "cooler", "W": "wind_turbine", "K": "dome_kit", "R": "refractory_ingot"})
shaped("tunnel_kit", ["S", "D", "S"], {"S": "hull_section", "D": "pressure_door"})
shaped("greenhouse_kit", ["HLH", "HKH", "HHH"], {"H": "hydroponic_bed", "L": "grow_lamp", "K": "dome_kit"})
shaped("tungsten_plating", ["PP", "PP"], {"P": "tungsten_plate"}, 16)
print("refit ok")
