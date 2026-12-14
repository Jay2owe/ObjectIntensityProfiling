def analyze(a, signal) {
    def result = oip.ObjectIntensityProfiling.run(a, [Signal: signal])
    def table = oip.OipTables.summaries(result)
    return [result: result, table: table]
}

def stack = { title, shift, multiplier ->
    def pixels = new ij.ImageStack(64, 64)
    for (int z = 1; z <= 5; z++) {
        def plane = new ij.process.ShortProcessor(64, 64)
        if (z >= 2 && z <= 4) {
            for (int id = 1; id <= 4; id++) {
                int x = 12 + 32 * ((id - 1) % 2) + shift
                int y = 12 + 32 * ((id - 1) >> 1)
                plane.setValue(id * multiplier)
                plane.setRoi(x, y, 8, 8)
                plane.fill()
                plane.resetRoi()
            }
        }
        pixels.addSlice(plane)
    }
    new ij.ImagePlus(title, pixels)
}
def a = stack("Source", 0, 1)
def signal = stack("Signal", 0, 50)

def run = analyze(a, signal)
def result = run.result
def table = run.table
println table.size()
if (table.size()) println table.getRowAsString(0)
// Uncomment to display or export. Choose an unused filename.
// table.show("Measurements")
// table.saveAs(new File(System.getProperty("user.home"), "measurements.csv").path)
def output = System.getProperty("practice.csv")
if (output) table.saveAs(output)
return table
