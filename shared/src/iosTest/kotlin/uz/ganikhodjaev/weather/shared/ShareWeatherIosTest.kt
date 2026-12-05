package uz.ganikhodjaev.weather.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlinx.cinterop.ExperimentalForeignApi
import platform.CoreGraphics.CGRectMake
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIModalPresentationPopover
import platform.UIKit.UIUserInterfaceIdiomPad
import platform.UIKit.UIViewController
import platform.UIKit.popoverPresentationController

@OptIn(ExperimentalForeignApi::class)
class ShareWeatherIosTest {
    @Test
    fun ipadPopoverIsAnchoredToThePresentingView() {
        val presenter = UIViewController()
        presenter.view.setFrame(CGRectMake(0.0, 0.0, 1024.0, 768.0))
        val controller = UIViewController()

        configureSharePresentation(controller, presenter, UIUserInterfaceIdiomPad)

        assertEquals(UIModalPresentationPopover, controller.modalPresentationStyle)
        val popover = assertNotNull(controller.popoverPresentationController)
        assertEquals(presenter.view, popover.sourceView)
        assertEquals(presenter.view.bounds, popover.sourceRect)
    }

    @Test
    fun activityControllerUsesThePresentationForTheCurrentDevice() {
        val controller = UIActivityViewController(listOf("Nimbo weather"), null)
        val systemStyle = controller.modalPresentationStyle
        val presenter = UIViewController()
        presenter.view.setFrame(CGRectMake(0.0, 0.0, 1024.0, 768.0))

        configureSharePresentation(controller, presenter)

        if (presenter.traitCollection.userInterfaceIdiom == UIUserInterfaceIdiomPad) {
            assertEquals(UIModalPresentationPopover, controller.modalPresentationStyle)
            val popover = assertNotNull(controller.popoverPresentationController)
            assertEquals(presenter.view, popover.sourceView)
            assertEquals(presenter.view.bounds, popover.sourceRect)
        } else {
            assertEquals(systemStyle, controller.modalPresentationStyle)
        }
    }
}
