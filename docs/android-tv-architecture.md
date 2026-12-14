# Remote navigation

URL2TV supports two input modes because websites do not all expose interactive elements in the same way.

## D-pad mode (default)

The remote's directional keys and OK/Enter are passed to Android WebView. This is the preferred mode for websites with keyboard-accessible controls and proper focus handling.

## Pointer mode

Press the remote's **MENU** or **INFO** key to toggle pointer mode. The arrow keys move an on-screen cursor and OK/Enter sends a tap to the WebView at that position. Press MENU or INFO again to return to normal D-pad navigation. BACK exits pointer mode first; a subsequent BACK follows normal WebView history behaviour.

Pointer mode is a compatibility fallback for sites whose custom cards, menus or controls are clickable but are not exposed as keyboard-focusable elements. It does not make every desktop-only site compatible: hover-only controls, canvas applications, cross-origin restrictions, DRM/player limitations and sites that deliberately block touch input may still need site-specific or native integration.

## Device verification

The implementation must be tested with a physical Android TV device and its actual remote. Verify:
- MENU/INFO toggles modes and the pointer is visible.
- Arrow keys move the pointer without scrolling or moving page focus.
- OK/Enter activates a card under the pointer.
- MENU/INFO returns to D-pad mode.
- BACK exits pointer mode, then navigates WebView history.
- Ordinary D-pad navigation remains unchanged when pointer mode is off.
