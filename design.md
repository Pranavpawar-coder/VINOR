# BitChord UI & Design System Specification

> **A Comprehensive Architectural & Visual Blueprint for Recreating the BitChord Interface**  
> *Inspired by Apple Music's Signature Aesthetics, iOS 18/26 Liquid Glass Architecture, and Modern Fluid Physics.*

---

## 1. Executive Overview & Design DNA

BitChord is a high-fidelity YouTube Music client engineered around the design ethos of **Apple Music** combined with modern **Liquid Glass** material physics. The interface eliminates visual clutter in favor of deep optical depth, translucency, artwork-driven ambient lighting, and organic spring-based micro-interactions.

### 1.1 Core Design Pillars

1. **Liquid Glass & Frosted Translucency**  
   Every persistent chrome element (floating navigation bar, mini-player, top bar, and contextual menus) floats above content with real-time backdrop sampling, dual-layer Gaussian blur, refractive lens distortion, and specular edge lighting.
2. **Dynamic Chromatic Adaptation (Ambient Mesh Backdrop)**  
   The player and detail headers dynamically inherit their visual soul from the currently playing album artwork. Instead of crude average color fills, the engine computes a 6×6 geometric mesh of averaged color points, inverting and rotating them below the seam to eliminate distracting mirror artifacts while producing an immersive, undulating GPU-accelerated background.
3. **Fluid Micro-physics & Gestural Cohesion**  
   No screen transition is a static jump. Opening the player is a continuous mathematical docking flight (`PlayerDock`): the 40dp thumbnail in the mini-player interpolates position, scale, and corner radius directly into the full 300dp+ album sleeve. Drag gestures feature velocity-sensitive flick thresholds and non-linear spring damping (`dampingRatio = 0.72`).
4. **Apple-Grade Typographic Hierarchy & Restraint**  
   Strict typographic scaling using **SF Pro Display** and **SF Pro Rounded**. Emphasis is placed on optical sizing, generous touch targets, subtle drop shadows on text over vibrant art, and uncluttered metadata.

---

## 2. Design Tokens & System Foundation

### 2.1 Color Palette & Materials

```
┌────────────────────────────────────────────────────────────────────────┐
│                              COLOR SYSTEM                              │
├───────────────────────┬───────────────────────┬────────────────────────┤
│ Token                 │ Hex / Value           │ Application            │
├───────────────────────┼───────────────────────┼────────────────────────┤
│ Background (Dark)     │ #000000 (Pure OLED)   │ Main app canvas        │
│ Background (Light)    │ #FFFFFF               │ Light theme canvas     │
│ Surface (Dark)        │ #0D0D0F               │ Sticky sheets, dialogs │
│ Surface (Light)       │ #F7F7F9               │ Light cards & dialogs  │
│ Surface Variant       │ #1C1C1E (iOS System 6)│ Card backgrounds       │
│ Surface Variant Light │ #F2F2F7               │ Light card background  │
│ Outline / Divider     │ #2C2C2E               │ Hairline borders       │
│ Outline Light         │ #E5E5EA               │ Light dividers         │
│ Text Primary          │ #FFFFFF / #000000     │ Titles, active lyrics  │
│ Text Secondary        │ #8E8E93 / #6E6E73     │ Subtitles, timestamps  │
│ Text Unsung Lyric     │ rgba(255,255,255,0.45)│ Upcoming lyric text    │
│ Text Backing Vocal    │ rgba(255,255,255,0.72)│ Secondary chorus lines │
│ Signature Accent Red  │ #FA2D48 (Apple Red)   │ Replay badges, alert   │
│ Scrubber Active Track │ rgba(255,255,255,0.92)│ Played seekbar fill    │
│ Scrubber Inactive     │ rgba(255,255,255,0.26)│ Unplayed seekbar track │
│ Liquid Glass Highlight│ rgba(255,255,255,0.18)│ Top/rim specular edge  │
│ Liquid Glass Tint     │ rgba(20, 20, 24, 0.65)│ Glass body fill        │
└───────────────────────┴───────────────────────┴────────────────────────┘
```

### 2.2 Dynamic Artwork Extraction Palette

For every song or album, BitChord derives 4 harmonic colors:
- **`Dominant`**: Used for subtle top status bar wash and hero backdrop tint.
- **`Vibrant Accent`**: Used for Play/Shuffle CTA buttons, liked heart icons, and lyric progress glows.
- **`Secondary Muted`**: Used for gradient underlays and secondary text on detail headers.
- **`Mesh Points`**: A 6×6 matrix of sampled hex colors used to power the real-time background shader.

### 2.3 Typography Scale (SF Pro Display / SF Pro Rounded)

| Token | Size | Line Height | Weight | Tracking | Purpose |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Hero Display** | 34sp | 41sp | Bold (700) | -0.4px | Detail view titles, Replay statistics |
| **Title 1** | 28sp | 34sp | Bold (700) | -0.3px | Page headers ("Listen Now", "Explore", "Library") |
| **Title 2** | 22sp | 28sp | Bold (700) | -0.2px | Section shelf titles ("Quick picks", "For You") |
| **Title 3** | 20sp | 25sp | SemiBold (600) | 0.0px | Modal bottom sheet titles, dialog headers |
| **Headline** | 17sp | 22sp | SemiBold (600) | -0.4px | Now Playing song title, track row primary |
| **Body** | 17sp | 22sp | Regular (400) | -0.4px | Standard reading text, editorial bios |
| **Callout** | 16sp | 21sp | Regular (400) | -0.3px | Action buttons, search bar query input |
| **Subhead** | 15sp | 20sp | Regular (400) | -0.2px | Track row artist name, playlist subtitle |
| **Footnote** | 13sp | 18sp | Regular (400) | -0.1px | Metadata credits, timestamps, album release date |
| **Caption 1** | 12sp | 16sp | Medium (500) | 0.0px | Seekbar elapsed/remaining times, quality badge |
| **Caption 2** | 11sp | 13sp | SemiBold (600) | +0.1px | Explicit [E] badge, Lossless/Hi-Res chip |
| **Lyric Lead** | 28sp | 36sp | Bold (700) | -0.2px | Active synced lyric line |
| **Lyric Backing** | 23sp | 29sp | SemiBold (600) | -0.1px | Answering vocal secondary lyric |

### 2.4 Spacing & Geometry Rules

```
┌─────────────────────────────────────────────────────────────┐
│                      SPACING MATRIX                         │
├──────────────────────────┬──────────┬───────────────────────┤
│ Constant                 │ Value    │ Description           │
├──────────────────────────┼──────────┼───────────────────────┤
│ PAGE_GUTTER              │ 16dp     │ Default screen margin │
│ PLAYER_GUTTER            │ 30dp     │ Full player margin    │
│ HEADER_GUTTER            │ 24dp     │ Detail header margin  │
│ ROW_PADDING_VERTICAL     │ 8dp      │ Song row top/bottom   │
│ ROW_PADDING_HORIZONTAL   │ 12dp     │ Song row left/right   │
│ PILL_INSET               │ 6dp      │ Floating bar inner gap│
│ GESTURE_BAR_FLOOR        │ 15dp     │ Navigation bar floor  │
│ TAB_VERTICAL_PADDING     │ 9dp      │ Tab item height bal.  │
│ TAB_ICON_LABEL_GAP       │ 2dp      │ Tab glyph to label    │
│ ART_CORNER (Thumbnail)   │ 8dp      │ Standard artwork rad. │
│ SLEEVE_SHAPE (Detail)    │ 12dp     │ Album page cover rad. │
│ PLAYER_ART_CORNER        │ 16dp / 50% Full player cover rad.│
│ PILL_RADIUS              │ 50%      │ Full capsule shape    │
└──────────────────────────┴──────────┴───────────────────────┘
```

---

## 3. Master Component Specifications

### 3.1 Liquid Glass Navigation Bar (`GlassNavBar`)

The bottom navigation is an iOS 18/26 inspired **folding liquid glass bar**. Rather than stacking a mini-player over a static bottom tab bar, it combines both into an intelligent dual-state floating island.

```
Expanded State (Top: Now Playing Pill | Bottom: Tabs + Detached Search):
┌─────────────────────────────────────────────────────────────────┐
│  [■ 40dp Art]  Song Title — Artist          [►] [⏭]   (56dp H) │
└─────────────────────────────────────────────────────────────────┘
┌───────────────────────────────────────────────┐   ┌───────────┐
│   [⌂ Home]    [✦ Explore]    [☵ Library]      │   │ [⌕ Search]│
└───────────────────────────────────────────────┘   └───────────┘

Collapsed / Inline State (Driven dynamically by page scroll):
┌─────────────────────────────────────────────────────────────────┐
│ [⌂ Home]   │   [■ Art] Song Title       [►]   │   [⌕ Search]   │
└─────────────────────────────────────────────────────────────────┘
```

#### Detailed Specifications:
- **Expanded Layout**:
  - Upper Capsule (Now Playing): 56dp height, pill shape (28dp radius), width spans screen width minus `32dp` padding (max width `560dp`).
  - Lower Capsule (Tab Row): Inset by `6dp` from the now playing capsule. Holds Home, Explore, and Library tabs with a traveling glass selection indicator pill (`GlassSelectionPill`).
  - Search Capsule: An independent circular glass button (diameter equal to tab bar height) floating to the right of the tab capsule.
- **Scroll-Driven Collapse Mechanism**:
  - Downward scroll progressively folds the bar: the tabs shrink down to only the currently selected tab, the now-playing capsule compresses horizontally into the center slot, and the whole bar coalesces into a single 56dp inline floating strip.
  - Upward scroll immediately expands it back with spring physics (`stiffness = Spring.StiffnessMediumLow`, `dampingRatio = 0.72`).
- **Material Shader Pipeline**:
  - Real-time `RenderNode` backdrop sampling.
  - Blur radius: `8dp`.
  - Lens distortion: `lensHeight = 0.5f`, `lensAmount = 0.5f`.
  - Vibrancy: `1.0f`.
  - Top highlight rim: `1px solid rgba(255, 255, 255, 0.20)` with a subtle inner drop shadow.

---

### 3.2 Floating Mini-Player (`MiniPlayer`)

The fallback mini-player used when Liquid Glass is disabled or when resting in standalone mode.

```
┌─────────────────────────────────────────────────────────────────┐
│  [■ 40dp Art]   Song Title                     [►]     [⏭]     │
│   (8dp Rad)     Artist Name — Album           (32dp)   (32dp)   │
└─────────────────────────────────────────────────────────────────┘
│◄───────── 12dp ─────────►│                     │◄─ 8dp ─►│
Total Height: 56dp | Corner Radius: 28dp | Elevation: 12dp Shadow
```

#### Detailed Specifications:
- **Geometry**:
  - Total Height: `56dp`.
  - Pill Corner Radius: `28dp`.
  - Padding: Horizontal `12dp` (clears the curved semicircle ends), Vertical `8dp`.
  - Max Width: `560dp` (horizontally centered on large screens).
- **Artwork Thumbnail**:
  - Size: `40dp × 40dp`.
  - Corner Radius: `8dp` (`ART_CORNER`).
  - Border: Hairline `0.5dp` translucent border (`rgba(255,255,255,0.12)`) to prevent dark album art from bleeding into dark backgrounds.
- **Transport Controls**:
  - Touch Slots: `40dp × 40dp` touch target (`GLYPH_SLOT = 40.dp`).
  - Icons: `32dp × 32dp` vector glyphs (`GLYPH_SIZE = 32.dp`).
  - Spacing: `8dp` between Play/Pause and Next Skip (`TRANSPORT_GAP = 8.dp`).
  - Buffering State: Play icon smoothly transitions into a `22dp` circular progress indicator spinner.
- **Gesture Mechanics**:
  - **Horizontal Track Skip Swipe**: Horizontal drag with threshold `72dp` (`TRACK_SWIPE_THRESHOLD`). Dragging displays an optical drag offset with spring snap-back. Crossing threshold initiates track skip with haptic tick.
  - **Vertical Pull-to-Expand**: Upward drag passes touch coordinates into `PlayerSheetMotion` and launches the full-screen player docking flight.

---

### 3.3 Now Playing Full-Screen & Docking Flight (`NowPlayingScreen`)

```
┌─────────────────────────────────────────────────────────────────┐
│ [— Dismiss Strip (32dp)]                                        │
│                                                                 │
│                 ┌─────────────────────────────┐                 │
│                 │                             │                 │
│                 │                             │                 │
│                 │     Album Artwork Sleeve    │                 │
│                 │      320dp × 320dp          │                 │
│                 │      (16dp Rounded Corner)  │                 │
│                 │                             │                 │
│                 │  [• Video/Audio Pill (12dp)]│                 │
│                 └─────────────────────────────┘                 │
│                                                                 │
│   Song Title Headline (17sp Bold)                     [♡] [⋯]   │
│   Artist Name Subhead (15sp Regular)                            │
│                                                                 │
│   ═════════════════════●─────────────────────────────────────   │
│   [ThinSlider Scrubber: 7dp Idle / 12dp Active]                 │
│   0:42                  [ Lossless • FLAC ]             -3:18   │
│                                                                 │
│          [🔀 Shuffle]    [⏮]    [ ▶ Play ]    [⏭]    [🔁]       │
│                                                                 │
│   [🔈 ───────────────●──────────────── 🔊 Volume Slider]        │
│                                                                 │
│   [💬 Lyrics Toggle]     [☊ Audio Output]     [☰ Queue Toggle]  │
└─────────────────────────────────────────────────────────────────┘
```

#### Detailed Specifications:
- **Artwork Sleeve States & Poses**:
  - **Settled / Playing**: Scale `1.0f`.
  - **Paused**: Shrinks to `0.88f` scale using `CubicBezierEasing(0.215, 0.61, 0.355, 1.0)` over `500ms`.
  - **Scrubbing / Dragging**: Responds to seekbar drag by scaling to `0.94f`. Paused state always overrides scrub scale.
- **The Docking Flight Algorithm (`PlayerDock`)**:
  - On open/close, the artwork is projected through an off-screen coordinate portal.
  - Interpolates from `{x, y, w: 40dp, h: 40dp, r: 8dp}` to `{x, y, w: 320dp, h: 320dp, r: 16dp}` matching the exact finger travel.
  - Non-artwork elements (controls, lyrics, buttons) fade out in the first `15%` of the downward swipe (`DOCK_FADE_LEAD = 0.15f`).
- **Sleeve Collapse to Header (Queue / Lyrics Drawer Mode)**:
  - Dragging upward on the artwork sleeve or tapping the lyrics/queue buttons triggers sleeve collapse.
  - Carry Fraction: `0.30f` (dragging 30% of travel commits the animation).
  - Flick Velocity: `450 px/sec` triggers instant transition regardless of distance.
  - Duration: `420ms` (`QUEUE_TRAVEL_MS`).
  - Final Pose: Sleeve transforms into a `54dp` compact thumbnail inside a `60dp` sticky top header, giving 100% of vertical space to the scrolling lyrics or reorderable queue.

---

### 3.4 Dynamic Ambient Mesh Gradient Backdrop (`ArtworkMeshBackdrop`)

Unlike simplistic CSS background blurs that wash out into grey or produce harsh banding, BitChord uses an algorithmic **Mesh Gradient Texture**:

```
Algorithm Flow:
[Album Art Image] ──► [Scale down to 6×6 Grid] ──► [Calculate Mean RGB per Cell]
                             │
                             ▼
     ┌──────────────────────────────────────────────────┐
     │ Cell (0,0)  Cell (0,1)  Cell (0,2) ... Cell (0,5)│ ◄── Top Row (Seam Pinned)
     ├──────────────────────────────────────────────────┤
     │ Flipped Vertically & Rotated 90° Below Seam      │ ◄── Prevents mirror face
     │ to destroy recognizable column alignment         │     artifacts
     └──────────────────────────────────────────────────┘
                             │
                             ▼
[Upload 6×6 Matrix to GPU Texture] ──► [Draw with Hardware Bilinear Filtering]
```

- **Seam Pinning**: The top row of color cells directly matches the bottom edge of the album cover sleeve, ensuring seamless optical alignment.
- **Reflection Disruption**: Rotating and inverting the lower cells ensures that eyes do not perceive mirror images of faces or typography.
- **Performance**: Rendered as a microscopic 6×6 bitmap drawn via a single bilinear hardware quad. Costs `< 0.2ms` GPU time per frame (compared to 36 expensive radial gradients).
- **Motion Rate**: When Canvas motion artwork is playing, the mesh samples the video every `3,000ms` (`MESH_REFRESH_MS`) and smoothly morphs over `800ms`.

---

### 3.5 Hairline Scrubber Slider (`ThinSlider`)

Designed to match Apple Music's iOS 17/18 scrubber:

```
Idle State:
──────────────────────●──────────────────────────────────────────── (7dp H)

Active Drag / Touch State:
══════════════════════●════════════════════════════════════════════ (12dp H)
(Expands with Spring.DampingRatioMediumBouncy, touch area: 44dp H)

Loading / Version Switching State (Travelling Sheen):
░░░░░░░░░░░░░░░░░░░░░░▓▓▓▓▓▓▓▓░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░ (Travelling shimmer)
```

- **Idle Height**: `7dp` capsule.
- **Active Drag Height**: `12dp` capsule (animates with spring physics: `DampingRatioMediumBouncy`, `StiffnessMediumLow`).
- **Touch Target**: Invisible `44dp` vertical hit-box to ensure effortless thumb acquisition.
- **Knob Elimination**: Completely knobless. The playhead is simply the boundary where the bright white capsule meets the translucent track.
- **Travelling Sheen Shimmer**: When switching between YouTube video audio and Hi-Res lossless stream, an animated linear specular gradient travels across the full bar to indicate audio buffering without jarring layout shifts.
- **Automix Transition Window**: Highlights the planned 0–12s crossfade mixing window directly on the track with an elevated brightness segment.

---

### 3.6 Apple-Style Synchronized Karaoke Lyrics (`PlayerLyrics`)

The lyrics engine replicates Apple Music's benchmark lyric presentation:

```
┌─────────────────────────────────────────────────────────────────┐
│                                                                 │
│   Past line already sung (white, 0.45 alpha)                    │
│                                                                 │
│   ★ ACTIVE LINE BEING SUNG (White 1.0 Alpha + Letter Bloom Glow)│
│     "And I will al - ways   love   you"                         │
│     [══ Word-by-word sweeping linear progress ══►]              │
│                                                                 │
│        (Backing Vocal Answering Voice: 23sp, 0.72 Alpha)        │
│        "Ooh, always love you..."                                │
│                                                                 │
│   Upcoming line not yet reached (white, 0.45 alpha)             │
│                                                                 │
│   [••• Instrumental break animated counter dots •••]           │
└─────────────────────────────────────────────────────────────────┘
```

- **Active vs Inactive Opacity**: Active line is `1.0f` white; unsung and passed lines drop to `0.45f` alpha (`UNSUNG_ALPHA = 0.45f`).
- **Syllable Sweeping Progress**: Words animate their fill using a clip gradient driven by millisecond-accurate lyric clocks (`LyricClock.kt`).
- **Letter Bloom Glow**: Held vocal notes trigger a Gaussian letter bloom (`GLOW_ALPHA = 0.62f`, `GLOW_RADIUS = 6.dp`). Room is reserved around the glyphs (`GLOW_ROOM = 10.dp`) to prevent bounding box clipping.
- **Backing Vocals**: Rendered at `23sp` font size, `0.72` alpha, indented under the primary lead vocal. Fades in `250ms` before sung and smoothly slides up by `6dp` (`BACKING_RISE = 6.dp`).
- **Instrumental Break Counter**: Sections with no vocals display 3 pulsing animated dots that fill proportionally to elapsed musical bars.
- **Auto-Scroll Spring Centering**: As lines progress, `LazyListState` uses spring interpolation to maintain the active singing line precisely at 38% from the top of the viewport.

---

### 3.7 Contextual Haptic Touch Popovers (`HeldContextMenu`)

Long-pressing any track row or album card triggers an iOS Haptic Touch style interaction:
- **Card Lift**: The pressed item scales up by `1.04x` with a brightened rim highlight.
- **Backdrop Dimming**: The entire background dips to 40% luminance with an `18dp` Gaussian blur.
- **Glass Action Popover**: A floating liquid glass menu appears adjacent to the card with actions:
  - *Play Next* (Icon: `ic_play_next`)
  - *Add to Queue* (Icon: `ic_queue_add`)
  - *Go to Artist* (Icon: `ic_artist`)
  - *Go to Album* (Icon: `ic_album`)
  - *Download Track* (Icon: `ic_download`)
  - *Share Song Link* (Icon: `ic_share`)

---

## 4. Screen-by-Screen Layout & UI Breakdown

### 4.1 Screen 1: Home View (`HomeScreen`)

```
┌─────────────────────────────────────────────────────────────────┐
│ [BitChord Logo / Title]              [⤓ Downloads] [👤 Profile] │
├─────────────────────────────────────────────────────────────────┤
│ Listen Now (Title 1, 28sp Bold)                                 │
│                                                                 │
│ Recents (Title 2, 22sp Bold)                                    │
│ ┌──────────────────────┐ ┌──────────────────────┐               │
│ │ [■] Song 1           │ │ [■] Song 5           │  ◄── 4 rows   │
│ │ [■] Song 2           │ │ [■] Song 6           │      per col. │
│ │ [■] Song 3           │ │ [■] Song 7           │      horizontal│
│ │ [■] Song 4           │ │ [■] Song 8           │      scroll   │
│ └──────────────────────┘ └──────────────────────┘               │
│                                                                 │
│ Quick Picks (Horizontal Shelf of 160dp Album Cards)             │
│ ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐          │
│ │ [Art]    │  │ [Art]    │  │ [Art]    │  │ [Art]    │          │
│ │ Title    │  │ Title    │  │ Title    │  │ Title    │          │
│ │ Artist   │  │ Artist   │  │ Artist   │  │ Artist   │          │
│ └──────────┘  └──────────┘  └──────────┘  └──────────┘          │
│                                                                 │
│ Recommended Stations (Hero Shelf - 280dp × 160dp Aspect Cards)  │
│ ┌─────────────────────────┐  ┌─────────────────────────┐        │
│ │ [Widescreen Hero Art]   │  │ [Widescreen Hero Art]   │        │
│ │ Station Title           │  │ Station Title           │        │
│ └─────────────────────────┘  └─────────────────────────┘        │
└─────────────────────────────────────────────────────────────────┘
```

#### Layout Rules:
- **Header Top Bar**: Frosted glass top bar. Right side contains Download Manager icon, Account switch icon, and App Update chip.
- **Recents Grid**: Structured into vertical columns of 4 songs each (`RECENT_TRACKS_PER_COLUMN = 4`), allowing users to browse 16 recent songs in a single swipe without taking up vertical page length.
- **Equalizer Animation**: Any song actively playing in the list displays animated vertical equalizer bars (`SearchPlayingBars`) over the artwork thumbnail.

---

### 4.2 Screen 2: Explore View (`ExploreScreen`)

```
┌─────────────────────────────────────────────────────────────────┐
│ Explore (Title 1, 28sp Bold)                                    │
│                                                                 │
│ Top Charts & New Releases                                       │
│ ┌───────────────────────────┐  ┌───────────────────────────┐    │
│ │ Global Top 50             │  │ New Music Daily           │    │
│ │ (Large Banner Card)       │  │ (Large Banner Card)       │    │
│ └───────────────────────────┘  └───────────────────────────┘    │
│                                                                 │
│ Moods & Genres (2-Column Responsive Adaptive Grid)              │
│ ┌──────────────────────┐  ┌──────────────────────┐              │
│ │ ♫ Pop                │  │ ⚡ Rock               │  100dp H    │
│ │ (Vibrant Tinted Card)│  │ (Vibrant Tinted Card)│  Rounded 12dp│
│ ├──────────────────────┤  ├──────────────────────┤              │
│ │ ☕ Chill / Focus      │  │ 🎧 Hip-Hop           │              │
│ └──────────────────────┘  └──────────────────────┘              │
└─────────────────────────────────────────────────────────────────┘
```

#### Layout Rules:
- **Category Cards**: 2-column grid on phones, 3 to 4 columns on tablets (`moodColumns(maxWidth)`).
- **Vibrant Gradients**: Each genre card features a 45-degree diagonal dual-color gradient with bold typography bottom-aligned.

---

### 4.3 Screen 3: Library View (`LibraryScreen`)

```
┌─────────────────────────────────────────────────────────────────┐
│ Library (Title 1, 28sp Bold)            [+ New] [⇅ Sort] [⊞ Grid]│
├─────────────────────────────────────────────────────────────────┤
│ Quick Filter Chips: [Playlists] [Albums] [Artists] [Downloaded] │
│                                                                 │
│ On Device & Local Files (Horizontal Shelf)                      │
│ ┌──────────────┐  ┌──────────────┐  ┌──────────────┐            │
│ │ 📁 Downloads │  │ 💾 Internal  │  │ ☁ WebDAV/SMB │            │
│ └──────────────┘  └──────────────┘  └──────────────┘            │
│                                                                 │
│ Playlists & Saved Collections                                   │
│ ┌─────────────────────────────────────────────────────────────┐ │
│ │ [■ Art]  Liked Songs (Pinned Smart Playlist)                │ │
│ │          248 tracks • Auto-synced                           │ │
│ ├─────────────────────────────────────────────────────────────┤ │
│ │ [■ Art]  Late Night Chill                                   │ │
│ │          42 tracks • Updated 2 days ago                     │ │
│ └─────────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

#### Layout Rules:
- **Smart Pinned Card**: "Liked Music" sits at the top of the collections list with a dedicated gradient heart cover.
- **External Stores**: Seamless integration with Spotify Playlists, Local Android storage, WebDAV cloud, and SMB network shares.
- **Sort Selector**: Popover offering: Recently Added, Alphabetical (A–Z), Recently Played, and Custom Reorder.

---

### 4.4 Screen 4: Search View (`SearchScreen`)

```
┌─────────────────────────────────────────────────────────────────┐
│ ┌─────────────────────────────────────────────────────────────┐ │
│ │ [⌕] Search songs, artists, albums...            [⊗ Clear]   │ │
│ └─────────────────────────────────────────────────────────────┘ │
│                                                                 │
│ Filter Pills: [● All] [Songs] [Albums] [Artists] [Playlists]    │
│                                                                 │
│ Recent Searches (History Tags):                                 │
│ [⟲ Daft Punk ✕]   [⟲ Radiohead ✕]   [⟲ The Weeknd ✕]            │
│                                                                 │
│ Search Results:                                                 │
│ Top Result:                                                     │
│ ┌─────────────────────────────────────────────────────────────┐ │
│ │ [■ 64dp Art]  Starboy                                       │ │
│ │               Song • The Weeknd ft. Daft Punk       [▶ Play]│ │
│ └─────────────────────────────────────────────────────────────┘ │
│                                                                 │
│ Songs (Rows with Duration & Overflow Menu):                     │
│ [■] Starboy                 The Weeknd                3:50  [⋮] │
│ [■] I Feel It Coming        The Weeknd                4:29  [⋮] │
└─────────────────────────────────────────────────────────────────┘
```

#### Layout Rules:
- **Search Field**: 44dp height, rounded 12dp pill, background `#1C1C1E`, placeholder text in `#8E8E93`.
- **Keyboard Auto-focus**: Tapping the search bottom tab immediately triggers keyboard launch and focuses the input field.

---

### 4.5 Screen 5: Detail View (Album / Playlist / Artist) (`DetailScreen`)

```
┌─────────────────────────────────────────────────────────────────┐
│ [← Back]                                                  [⋮ More]│
│                                                                 │
│                 ┌─────────────────────────────┐                 │
│                 │                             │                 │
│                 │     Album Artwork Cover     │                 │
│                 │        (260dp × 260dp)      │                 │
│                 │        (12dp Radius)        │                 │
│                 └─────────────────────────────┘                 │
│                                                                 │
│                 Album Title (Hero 28sp Bold)                    │
│                 Artist Name • 2024 • Lossless                   │
│                                                                 │
│            ┌────────────────────┐   ┌────────────────────┐      │
│            │   [▶ Play]         │   │   [🔀 Shuffle]     │      │
│            │   (Vibrant Solid)  │   │   (Glass Frosted)  │      │
│            └────────────────────┘   └────────────────────┘      │
│                                                                 │
│ 1   Track Title One                         3:42   [♡]   [⋮]    │
│ 2   Track Title Two [E]                     4:15   [♡]   [⋮]    │
│ 3   Track Title Three                       2:58   [♡]   [⋮]    │
└─────────────────────────────────────────────────────────────────┘
```

#### Layout Rules:
- **Collapsible Large Parallax Header**: As the list scrolls, the album sleeve shrinks and fades, and the album title drops down into the sticky `FrostedTopBar`.
- **Artist Variant**: Artist detail pages replace the square sleeve with an edge-to-edge full-bleed artist photograph (`ARTIST_PHOTO_RATIO = 0.95f`), overlaying the artist's official typography logo (`ARTIST_LOGO_WIDTH = 0.82f`) and a giant 70dp circular Play button.

---

### 4.6 Screen 6: Apple Music Replay / Wrapped (`ReplayScreen`)

```
┌─────────────────────────────────────────────────────────────────┐
│ [✕ Close]                                              [↗ Share]│
│                                                                 │
│                   ★ REPLAY 2024 ★                              │
│                   (Signature Red Badge #FA2D48)                 │
│                                                                 │
│   You listened to                                               │
│   48,290 MINUTES                                                │
│   of music this year                                            │
│                                                                 │
│   #1 Top Artist                                                 │
│   ┌───────────────────────────────────────────────┐             │
│   │ [■ Artist Photo]  Kendrick Lamar              │             │
│   │                   4,120 minutes streamed      │             │
│   └───────────────────────────────────────────────┘             │
│                                                                 │
│   Top 5 Songs:                                                  │
│   1. Not Like Us ................. 142 plays                    │
│   2. Euphoria .................... 98 plays                     │
│   3. Like That ................... 84 plays                     │
└─────────────────────────────────────────────────────────────────┘
```

#### Layout Rules:
- Replay is styled with full OLED pitch black backgrounds, animated story progression bars at the top, high-contrast neon type treatments, and exportable Instagram Story / WhatsApp status share cards (`ReplayShareSheet.kt`).

---

## 5. Responsive & Adaptive Layout Strategy

```
Screen Width Breakpoints:
◄────────── 560dp ──────────►◄────────── 700dp ──────────►
    Phone Portrait             Phone Landscape / Foldable      Tablet / Desktop
  (Single Column + Sheet)       (2-Column Side-by-Side)    (2-Column Permanent)
```

### 5.1 Phone Portrait (`windowWidth < 560dp`)
- Layout: Vertically stacked single column.
- Navigation: Floating bottom bar with Liquid Glass collapse.
- Player: Raised modal bottom sheet covering 100% of viewport over main content.

### 5.2 Landscape & Tablet / Desktop (`windowWidth >= 560dp` in Landscape or `>= 700dp`)
- When rotated sideways or viewed on tablets/desktop:
  - **Left Pane (50% Width)**: Dedicated to the visual stage — Album Artwork Sleeve, real-time Ambient Mesh Backdrop, Canvas motion video, Lyrics display toggle, and AirPlay/Audio output route chips.
  - **Right Pane (50% Width)**: Dedicated to music control — Large Song Title & Artist credits, `ThinSlider` scrubber with timestamps, full transport controls, volume fader, and Up Next reorderable queue.

---

## 6. Motion, Physics & Gestures Engine

### 6.1 Spring Animation Tokens

All interactive elements utilize Compose / Framer Motion spring physics rather than artificial linear or cubic transitions:

```kotlin
// Tab indicator & mini-player bounce:
val TabSpring = spring<Float>(
    dampingRatio = 0.72f, // Prevents repetitive oscillatory ringing
    stiffness = Spring.StiffnessMediumLow
)

// ThinSlider scrubber height expansion:
val ScrubberSpring = spring<Dp>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessMediumLow
)

// Album artwork pause shrink:
val ArtworkScaleEasing = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1.0f)
val ArtworkScaleDuration = 500 // ms
```

### 6.2 Haptic Feedback Matrix

| Interaction | Haptic Feedback Type | Sensory Cue |
| :--- | :--- | :--- |
| **Tab Change** | Light Impact (`Haptic.Light`) | Crisp subtle tactile click |
| **Seekbar Scrub Tick** | Selection Click (`Haptic.Selection`) | Micro-tick as seconds scroll |
| **Track Swipe Skip** | Medium Impact (`Haptic.Medium`) | Solid physical confirmation |
| **Card Long-Press (3D Touch)**| Heavy Impact (`Haptic.Heavy`) | Deep tactile pop into popover |
| **Like / Heart Toggle** | Double Light Tap (`Haptic.Double`) | Heart pulse feedback |

---

## 7. Web & Cross-Platform Implementation Blueprint

To recreate this exact interface in modern Web technologies (React, Next.js, Vue, or Vanilla CSS/Canvas):

### 7.1 Liquid Glass Shader (CSS Blueprint)

```css
.liquid-glass-nav {
  position: fixed;
  bottom: calc(15px + env(safe-area-inset-bottom));
  left: 50%;
  transform: translateX(-50%);
  height: 56px;
  border-radius: 28px;
  background: rgba(20, 20, 24, 0.65);
  backdrop-filter: blur(20px) saturate(180%);
  -webkit-backdrop-filter: blur(20px) saturate(180%);
  border: 1px solid rgba(255, 255, 255, 0.15);
  box-shadow: 
    0 10px 30px -5px rgba(0, 0, 0, 0.5),
    inset 0 1px 1px 0 rgba(255, 255, 255, 0.25);
  display: flex;
  align-items: center;
  padding: 0 12px;
  z-index: 1000;
  transition: all 0.4s cubic-bezier(0.215, 0.61, 0.355, 1);
}
```

### 7.2 Hairline Scrubber with Travelling Sheen (CSS / Canvas Blueprint)

```css
.thin-slider {
  position: relative;
  width: 100%;
  height: 7px;
  border-radius: 3.5px;
  background: rgba(255, 255, 255, 0.26);
  cursor: pointer;
  transition: height 0.25s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.thin-slider:hover,
.thin-slider:active {
  height: 12px;
  border-radius: 6px;
}

.thin-slider-progress {
  height: 100%;
  background: rgba(255, 255, 255, 0.92);
  border-radius: inherit;
  position: relative;
}

/* Loading Travelling Sheen Animation */
.thin-slider.loading::after {
  content: '';
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  border-radius: inherit;
  background: linear-gradient(
    90deg, 
    transparent 0%, 
    rgba(255, 255, 255, 0.6) 50%, 
    transparent 100%
  );
  background-size: 200% 100%;
  animation: sheenSweep 1.5s infinite linear;
}

@keyframes sheenSweep {
  0% { background-position: -200% 0; }
  100% { background-position: 200% 0; }
}
```

### 7.3 Apple Karaoke Sweeping Lyrics (CSS Blueprint)

```css
.lyric-line {
  font-family: -apple-system, BlinkMacSystemFont, "SF Pro Display", sans-serif;
  font-size: 28px;
  font-weight: 700;
  line-height: 1.3;
  color: rgba(255, 255, 255, 0.45);
  margin-bottom: 24px;
  transition: all 0.35s ease;
  cursor: pointer;
}

.lyric-line.active {
  color: #ffffff;
  transform: scale(1.03);
  transform-origin: left center;
  text-shadow: 0 0 12px rgba(255, 255, 255, 0.62);
}

/* Word-by-word sweeping fill using background-clip */
.lyric-syllable-sweep {
  background: linear-gradient(
    90deg,
    #ffffff var(--sweep-progress, 0%),
    rgba(255, 255, 255, 0.45) var(--sweep-progress, 0%)
  );
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}
```

### 7.4 Mesh Gradient Generator Script (HTML5 Canvas Recipe)

```javascript
function generateArtworkMesh(imageElement) {
  const canvas = document.createElement('canvas');
  canvas.width = 6;
  canvas.height = 6;
  const ctx = canvas.getContext('2d');
  
  // Step 1: Draw downsampled image into 6x6 pixel grid
  ctx.drawImage(imageElement, 0, 0, 6, 6);
  const imgData = ctx.getImageData(0, 0, 6, 6);
  
  // Step 2: Extract color matrix & invert lower rows
  // Pass to WebGL shader or apply high-radius CSS blur (60px+) to canvas
  canvas.style.filter = 'blur(40px) saturate(160%)';
  return canvas;
}
```

---

## 8. Summary Checklist for UI Recreation

When developing the frontend recreation of BitChord, verify that:
- [ ] Base background is pure OLED black `#000000` with high-contrast `#FFFFFF` typography.
- [ ] Navigation bar uses the dual-state collapsing mechanism on scroll.
- [ ] Mini-player smoothly docks into the full player with continuous coordinate interpolation.
- [ ] Album cover sleeve scales down to 88% when paused and 94% when scrubbing.
- [ ] Scrubber slider has no knob, expands from 7dp to 12dp on press, and features a travelling sheen.
- [ ] Background features the 6×6 inverted mesh gradient derived from current album art.
- [ ] Lyrics engine supports syllable sweeping and letter bloom glow.
- [ ] Landscape and tablet screens render the two-column split layout.
- [ ] All gestures utilize spring physics with damping ratio `0.72`.
