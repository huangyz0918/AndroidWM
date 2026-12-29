# AndroidWM

[![Android CI](https://github.com/huangyz0918/AndroidWM/actions/workflows/android.yml/badge.svg)](https://github.com/huangyz0918/AndroidWM/actions/workflows/android.yml) [![Release](https://img.shields.io/github/v/release/huangyz0918/AndroidWM)](https://github.com/huangyz0918/AndroidWM/releases/latest) [![wiki](https://img.shields.io/badge/wiki-english-blue.svg)](https://github.com/huangyz0918/AndroidWM/blob/master/wikis/WIKI.md)

A lightweight Android library for visible and invisible image watermarks. [中文版本](./README-CN.md)

![AndroidWM](./images/logo.svg)

## Installation

AndroidWM is available from Maven Central. If you already use `google()` and `mavenCentral()`, skip the repository setup.

To migrate from the GitHub Maven repository, replace `com.huangyz0918` with `io.github.huangyz0918` and remove the AndroidWM repository from your settings. Keep only one group for each artifact to avoid duplicate classes. The 0.3.0 AARs and Java packages are unchanged.

Both artifacts require Android 7.0 (`minSdk 24`), `compileSdk 37` and AGP 9.1.0 or later. Check your minimum supported Android version before upgrading.

```gradle
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
```

Choose one dependency in your app module. The full library (`com.watermark.androidwm`) supports visible and invisible LSB watermarks. The light library (`com.watermark.androidwm_light`) supports visible watermarks only and has no native code.

```gradle
dependencies {
    implementation("io.github.huangyz0918:androidwm:0.3.0")
    // implementation("io.github.huangyz0918:androidwm-light:0.3.0")
}
```

Examples below use the full library. Light keeps the original dimensions and omits `setOrigin`. Full scales the longer side to 1024 pixels by default. Use `WatermarkBuilder.create(context, bitmap, false)` to preserve the original dimensions.

[Build, test and release instructions](./BUILDING.md)

# Quick Start
### Build a Watermark
After downloading the library and adding it into your project, You can create a `WatermarkImage` or `WatermarkText` and do some pre-settings with their instance.

```java
    WatermarkText watermarkText = new WatermarkText(inputText)
            .setPositionX(0.5)
            .setPositionY(0.5)
            .setOrigin(new WatermarkPosition(0.5, 0.5))
            .setTextColor(Color.WHITE)
            .setTextFont(R.font.champagne)
            .setTextShadow(0.1f, 5, 5, Color.BLUE)
            .setTextAlpha(150)
            .setRotation(30)
            .setTextSize(20);
```

There are many attributes that can help you to make a customization with a text watermark or an image watermark. You can get more information from the documentation section that follows.

After the preparation is complete, you need a `WatermarkBuilder` to create a watermark image. You can get an instance from the `create` method of `WatermarkBuilder`, and, you need to put a `Bitmap` or an int `Drawable` as the background image first.

```java
    WatermarkBuilder
            .create(context, backgroundBitmap)
            .loadWatermarkText(watermarkText) // use .loadWatermarkImage(watermarkImage) to load an image.
            .getWatermark()
            .setToImageView(imageView);
```

![](https://i.loli.net/2018/09/01/5b8aa948a2020.png)

### Select the Drawing Mode
You can select normal mode (default) or tile mode in `WatermarkBuilder.setTileMode()`:

```java
    WatermarkBuilder
            .create(this, backgroundBitmap)
            .loadWatermarkText(watermarkText)
            .setTileMode(true) // select different drawing mode.
            .getWatermark()
            .setToImageView(backgroundView);
```

Boom! the watermark has been drawed now:

![](https://i.loli.net/2018/09/02/5b8b6617a50c5.png)

### Get the Output
You can create both text watermark and image watermark, and load them into your `WatermarkBuilder`. If you want to get the result bitmap, we also have a `.getOutputImage()` method for you after getting the watermark:

```java
    Bitmap bitmap = WatermarkBuilder
            .create(this, backgroundBitmap)
            .getWatermark()
            .getOutputImage();
```

### Build Multiple Watermarks
And if you want to add many watermarks at the same time, you can use a `List<>` to hold your watermarks. You can add the `List<>` into the background image by ` .loadWatermarkTexts(watermarkTexts)`, the same as watermark images:

```java
    WatermarkBuilder
            .create(this, backgroundBitmap)
            .loadWatermarkTexts(watermarkTexts)
            .loadWatermarkImages(watermarkImages)
            .getWatermark();
```

### Ways of Loading Resources
If you want to load a watermark image or a watermark text from a view or resources, you can use those methods:

```java
WatermarkText watermarkText = new WatermarkText(editText); // for a text from EditText.
WatermarkText watermarkText = new WatermarkText(textView); // for a text from TextView.
WatermarkImage watermarkImage = new WatermarkImage(imageView); // for an image from ImageView.
WatermarkImage watermarkImage = new WatermarkImage(this, R.drawable.image); // for an image from Resource.
```

The background loaded in `WatermarkBuilder` can be created from resources or `ImageView` too: 

```java
    WatermarkBuilder
            .create(this, backgroundImageView) // .create(this, R.drawable.background)
            .getWatermark();
```

If you didn't load a watermark ,the default value is as the same as background, nothing will be changed.

### Invisible Watermarks (beta)

Pass `true` for LSB watermarks. Save the bitmap returned by the callback as PNG at its original dimensions. Resizing or JPEG compression can damage the watermark. Frequency-domain support (`false`) remains unfinished.

```java
     WatermarkBuilder
            .create(this, backgroundBitmap)
            .loadWatermarkImage(watermarkBitmap)
            .setInvisibleWMListener(true, new BuildFinishListener<Bitmap>() {
                @Override
                public void onSuccess(Bitmap object) {
                    if (object != null) {
                       // do something...
                    }
                }

                @Override
                public void onFailure(String message) {
                      // do something...
                }
            });
```

Use `WatermarkDetector.create(inputBitmap, true)` to detect the LSB watermark.

```java
     WatermarkDetector
            .create(inputBitmap, true)
            .detect(new DetectFinishListener() {
                @Override
                public void onSuccess(DetectionReturnValue returnValue) {
                       Bitmap watermarkImage = returnValue.getWatermarkBitmap();
                       String watermarkString = returnValue.getWatermarkString();
                 }

                @Override
                public void onFailure(String message) {
                       // do something...
                }
            });
```

Here are the Demos for Least Significant Bits (LSB) invisible watermark:

    
|  ![](https://i.loli.net/2018/09/06/5b90f8d80402b.gif)   | ![](https://i.loli.net/2018/09/06/5b90f8d7936f9.gif) | 
| :-------------: | :-------------: | 
|    Invisible Text (LSB)   |   Invisible Image (LSB)    | 

For more information, please checkout [Wiki](https://github.com/huangyz0918/AndroidWM/blob/master/wikis/WIKI.md), enjoy yourself! :kissing_heart:


# License
```
   Copyright 2018 Yizheng Huang

   Licensed under the Apache License, Version 2.0 (the "License");
   you may not use this file except in compliance with the License.
   You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.

```
