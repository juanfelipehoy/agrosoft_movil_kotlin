package com.agrosoft.movil.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.darwin.NSObject
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class)
private class DelegadoFoto(
    private val alSeleccionar: (ByteArray) -> Unit
) : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {

    override fun imagePickerController(
        picker: UIImagePickerController,
        didFinishPickingMediaWithInfo: Map<Any?, *>
    ) {
        val imagen = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
        picker.dismissViewControllerAnimated(true, null)
        if (imagen != null) {
            val datos = UIImageJPEGRepresentation(imagen, 0.85)
            if (datos != null) alSeleccionar(datos.aBytes())
        }
    }

    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        picker.dismissViewControllerAnimated(true, null)
    }
}

@Composable
actual fun recordarSelectorFotos(onFoto: (ByteArray) -> Unit): SelectorFotos {
    val actual = rememberUpdatedState(onFoto)
    val delegado = remember { DelegadoFoto { bytes -> actual.value(bytes) } }

    fun abrir(sourceType: UIImagePickerControllerSourceType) {
        val raiz = controladorRaiz() ?: return
        val selector = UIImagePickerController()
        selector.sourceType = sourceType
        selector.delegate = delegado
        raiz.presentViewController(selector, true, null)
    }

    return remember(delegado) {
        SelectorFotos(
            desdeGaleria = {
                abrir(
                    UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary
                )
            },
            desdeCamara = {
                if (UIImagePickerController.isSourceTypeAvailable(
                        UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
                    )
                ) {
                    abrir(
                        UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
                    )
                } else {
                    abrir(
                        UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary
                    )
                }
            }
        )
    }
}

private fun controladorRaiz(): UIViewController? {
    var actual = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (actual?.presentedViewController != null) {
        actual = actual.presentedViewController
    }
    return actual
}

@OptIn(ExperimentalForeignApi::class)
private fun NSData.aBytes(): ByteArray {
    val tamano = length.toInt()
    if (tamano == 0) return ByteArray(0)
    val salida = ByteArray(tamano)
    salida.usePinned { fijado ->
        memcpy(fijado.addressOf(0), bytes, length)
    }
    return salida
}
