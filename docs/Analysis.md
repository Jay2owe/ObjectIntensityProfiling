# Object Intensity Profiling | Extract a radial intensity profile

[Use the Fiji interface](FIJI.md) | [Arguments](#arguments) | [Result object](#result-object) | [Worked example](#worked-example) | [Export CSV](#export-csv)

## Quick example

[Install the plugin](FIJI.md#install). [Download Practice.groovy](https://raw.githubusercontent.com/Jay2owe/ObjectIntensityProfiling/main/demo/Practice.groovy) with **Save link as**. Open the file in the Fiji Script Editor, select **Language > Groovy** and click **Run**. The script creates its own input and prints the row count and first row. It requires no plots.

The script defines `analyze(a, signal)`. To change settings, edit its opening lines. This is the complete wrapper around the plugin call.

```groovy
def analyze(a, signal) {
    def result = oip.ObjectIntensityProfiling.run(a, [Signal: signal])
    def table = oip.OipTables.summaries(result)
    return [result: result, table: table]
}
```

## Arguments

These are the settings used in this example. Optional alternatives are marked separately.

| Input or setting | Meaning |
| --- | --- |
| `a` | Integer object labels with zero background. |
| `signal` | Aligned intensity stack. Signal is the key used to retrieve this channel. |
| `run(a, [Signal: signal])` | Add another named image to the map to measure a second channel. |

## Result object

`run.table` is an ImageJ ResultsTable ready for export. It has **4 rows** in this run. `run.result` holds the plugin output, including details outside the table. The following names apply to `r = run.result` unless stated otherwise. Optional outputs may be empty or unavailable.

| Member | Meaning |
| --- | --- |
| `getParameters()` | Measurement settings. |
| `getProfiles()` | One profile per object. Use label to find an object and byPartner to select a signal. |
| `radialRaw` | Bin values on the selected partner profile. Empty bins can be NaN. |
| `getTextures(), getQuantizationRanges()` | Texture descriptors and the intensity ranges used to bin values. |
| `getAggregatedProfiles()` | Combined profiles across objects. |
| `getProfileClasses(), getClassMaps()` | Optional classes and spatial class assignments. |
| `getOutputDirectory()` | Destination when file output was requested. |

## Accessing results

Insert these lines immediately after `def run = analyze(a, signal)` in [the script](../demo/Practice.groovy). Row indices start at zero. Use the exact column heading, including spaces and units.

```groovy
def r = run.result
def object = r.getProfiles().find { it.label == 3 }
println object.byPartner["Signal"].radialRaw
println run.table.getHeadings()
if (run.table.size()) {
    println run.table.getValue("Label", 0)
}
```

## Worked example

The signal is constant inside each block. Label 3 has intensity 150 in occupied interior bins. Missing bins contain no samples and should stay separate from zero signal.

Selected columns from the practice CSV. For longer tables the first two rows and last row are shown.

| Source | Label | Voxel count | Partner | Radial core/edge |
| --- | --- | --- | --- | --- |
| Source | 1 | 192 | Signal | 1 |
| Source | 2 | 192 | Signal | 1 |
| Source | 4 | 192 | Signal | 1 |

To inspect all rows, uncomment `table.show("Measurements")` in the script.

## Export CSV

Insert this after the analysis call. The temporary filename prevents overwriting earlier results. The printed path identifies the saved file.

```groovy
def csv = File.createTempFile("measurements-", ".csv", new File(System.getProperty("user.home")))
run.table.saveAs(csv.path)
println csv.path
```

## Use your own data

Save the downloaded script in your home folder. In a **new** Groovy script, load its method without running the practice input. Replace the example paths or window titles with your own.

```groovy
def script = new GroovyShell(this.class.classLoader).parse(new File(System.getProperty("user.home"), "Practice.groovy"))
def a = ij.WindowManager.getImage("Source")
def signal = ij.WindowManager.getImage("Signal")
def run = script.analyze(a, signal)
def r = run.result
println run.table.size()
```

## Troubleshooting

Set voxel spacing before analysing anisotropic stacks. The practice stack uses unit spacing.
