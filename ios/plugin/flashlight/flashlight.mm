//
//  flashlight.m
//  flashlight
//
//  Created by Kyoz on 07/07/2023.
//

#import <Foundation/Foundation.h>
#import <AVFoundation/AVFoundation.h>

#ifdef VERSION_4_0
#include "core/object/class_db.h"
#else
#include "core/class_db.h"
#endif

#include "flashlight.h"

Flashlight *Flashlight::instance = NULL;

Flashlight::Flashlight() {
    instance = this;
    NSLog(@"initialize flashlight");
}

Flashlight::~Flashlight() {
    if (instance == this) {
        instance = NULL;
    }
    NSLog(@"deinitialize flashlight");
}

Flashlight *Flashlight::get_singleton() {
    return instance;
};


void Flashlight::_bind_methods() {
    ADD_SIGNAL(MethodInfo("flashlight_error", PropertyInfo(Variant::STRING, "error_code")));
    
    ClassDB::bind_method("toggle", &Flashlight::toggle);
}

void Flashlight::toggle(bool state) {
    AVCaptureDevice *device = [AVCaptureDevice defaultDeviceWithMediaType:AVMediaTypeVideo];
    AVCaptureTorchMode mode = state ? AVCaptureTorchModeOn : AVCaptureTorchModeOff;

    if (device == nil || !device.hasTorch || ![device isTorchModeSupported:mode]) {
        emit_signal("flashlight_error", "This device doesn't have a flashlight");
        return;
    }

    // Can be unavailable for a while, like when the device is too hot
    if (state && !device.isTorchAvailable) {
        emit_signal("flashlight_error", "The flashlight is not available now");
        return;
    }

    // Must have the lock before changing the mode, or the app will crash.
    // This fails when the camera is used by another app.
    NSError *error = nil;
    if (![device lockForConfiguration:&error]) {
        NSString *message = error.localizedDescription != nil ? error.localizedDescription : @"Can't use the flashlight now";
        NSLog(@"[GodotFlashlight] %@", message);
        emit_signal("flashlight_error", String::utf8(message.UTF8String));
        return;
    }

    device.torchMode = mode;
    [device unlockForConfiguration];
}
