;(function (config) {
    const fs = require('fs');
    const fontPath = "@STAR_UI_STARTUP_FONT@";

    config.plugins.push({
        apply(compiler) {
            const { Compilation, sources } = compiler.webpack;
            compiler.hooks.thisCompilation.tap('StarUiStartupFont', (compilation) => {
                compilation.fileDependencies.add(fontPath);
                compilation.hooks.processAssets.tap({
                    name: 'StarUiStartupFont',
                    // Avoid passing the full font through Terser, but preserve source map offsets.
                    stage: Compilation.PROCESS_ASSETS_STAGE_DEV_TOOLING - 1
                }, () => {
                    const mainChunk = compilation.entrypoints.get('main').getEntrypointChunk();
                    const mainFiles = Array.from(mainChunk.files).filter(name => /\.m?js$/.test(name));
                    if (mainFiles.length !== 1) {
                        throw new Error('Expected exactly one Star UI host entry script');
                    }
                    const fontSource = new sources.RawSource(fs.readFileSync(fontPath));
                    compilation.updateAsset(mainFiles[0], source => new sources.ConcatSource(fontSource, source));
                });
            });
        }
    });
})(config);
