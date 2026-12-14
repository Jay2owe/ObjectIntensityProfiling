# Object Intensity Profiling

Measure intensity from centre to edge.

[Run in Fiji](#run-in-fiji) | [Read and save results](#read-and-save-results) | [Worked example](#worked-example) | [Automation](#automation) | [Numerical results and CSV](Analysis.md)

## Install

In Fiji open **Help > Update... > Manage update sites**. Enable the site at `https://sites.imagej.net/Object-Intensity-Profiling/` or add it with **Add unlisted site**. Apply changes and restart Fiji. Check for **Plugins > Object Intensity Profiling**.

## Prepare your data

Open a label image and an aligned raw channel of matching dimensions and depth.

### Practice images

To make three example stacks without downloading data, run the [practice macro](#create-practice-stacks). Choose Practice A as labels and Practice signal as the raw image. Label 3 has a constant raw intensity of 150.

## Run in Fiji

1. Open **Plugins > Object Intensity Profiling**.
2. Select Open images, labels and your raw image.
3. Choose the reference channel, radial profile and object-mask sampling. Set the output folder and run.

![Label and raw image selection](../docs/images/oip-open-images-dialog.png)

Label and raw image selection.

## Settings

Object-mask sampling normalises position to the object. Whole-box sampling includes the padded box. Empty bins are blank.

## Read and save results

Inspect Per_Object_Profiles.csv for the object and bin of interest. ValueNorm depends on the selected normalisation. Preserve blank values when importing. Keep raw and normalised measurements distinct.

## Worked example

Use a filled circular label over a constant raw image. Occupied radial bins should have equal raw means. Brighten only the centre and compare inner bins.

### Example output

The signal is constant inside each block. Label 3 has intensity 150 in occupied interior bins. Missing bins contain no samples and should stay separate from zero signal.

| Source | Label | Voxel count | Partner | Radial core/edge |
| --- | --- | --- | --- | --- |
| Source | 1 | 192 | Signal | 1 |
| Source | 2 | 192 | Signal | 1 |
| Source | 4 | 192 | Signal | 1 |

[Reproduce this table with the practice script](Analysis.md#worked-example).

## Automation

[Run a self-contained Groovy example and export measurements](Analysis.md).

Open **Plugins > New > Macro** in Fiji. Replace Objects and DAPI with open window titles. Use the same raw name for the reference. Paste the command and choose **Run**.

```java
run("Object Intensity Profiling",
    "labels=[Objects] raw1=[DAPI] reference=[DAPI]");
```

### Create practice stacks

Open **Plugins > New > Macro** and run this block separately. It creates two label images and one raw signal. Use the window names in your analysis.

```java
// Run in Fiji with no project required. Creates three new images, leaving existing images alone.
newImage("Practice A", "16-bit black", 64, 64, 5);
a = getImageID();
newImage("Practice B", "16-bit black", 64, 64, 5);
b = getImageID();
newImage("Practice signal", "16-bit black", 64, 64, 5);
signal = getImageID();
for (z=2; z<=4; z++) {
    for (id=1; id<=4; id++) {
        x = 16 + 32*((id-1)%2);
        y = 16 + 32*floor((id-1)/2);
        selectImage(a);
        setSlice(z);
        square(x-4,y-4,id);
        selectImage(b);
        setSlice(z);
        square(x-2,y-4,id);
        selectImage(signal);
        setSlice(z);
        square(x-4,y-4,50*id);
    }
}
ids = newArray(a,b,signal);
for (i=0; i<ids.length; i++) {
    selectImage(ids[i]);
    setSlice(3);
    resetMinAndMax();
}
function square(left,top,value) {
    for (yy=top; yy<top+8; yy++)
        for (xx=left; xx<left+8; xx++)
            setPixel(xx,yy,value);
}
```

## Troubleshooting

If changing padding changes the profile, check whether whole-box sampling is selected.

## Command reference

- **Plugins > Object Intensity Profiling**
