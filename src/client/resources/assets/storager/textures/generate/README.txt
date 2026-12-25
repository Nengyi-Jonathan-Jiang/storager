The files in this folder were used to generate the default storager textures. To
run, make sure that your current working directory is the one that contains this
file, then run generate.py (no arguments needed). Make sure that the pillow (a
python image manipulation library) package is installed

Inputs: the materials/ folder contains 16x16 png textures of blocks to sample
        from. Each file's name MUST end in _block.png. Generated textures will
        be prefixed with the file name, minus the _block suffix.
        
        For example,
            materials/diamond_block.png
        generates files such as
            out/entity/chest/diamond_left.png

The generated directories in out/ should be copied back to storager/textures/

Originally, I have added the following blocks to the materials folder:
- Amethyst
- Chiseled Quartz
- Copper
- Diamond
- Emerald
- Gold
- Iron
- Lapis
- Redstone
Not all of these are used by the default config file, but they are included for
convenience