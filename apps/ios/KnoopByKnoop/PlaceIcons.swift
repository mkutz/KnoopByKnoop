import KnoopByKnoopCore
import UIKit

/// The icons of highlighted places on the map, see `map-planning` "Places useful on a ride": a
/// white glyph on a disc in the kind's colour with a white edge.
enum PlaceIcons {

  /// The disc's diameter in points, a little smaller than a knot badge's plate.
  private static let disc: CGFloat = 21
  /// The white edge around the disc, so it stands out on the light and the dark map.
  private static let edge: CGFloat = 1.5
  /// The glyph's size within the disc.
  private static let glyph: CGFloat = 12

  /// The SF Symbol of each kind, see `design.md` of `highlight-places-on-map`.
  static func symbol(_ kind: PlaceKind) -> String {
    switch kind {
    case .food: return "fork.knife"
    case .supermarket: return "cart.fill"
    case .bicycle: return "bicycle"
    case .railway: return "lightrail.fill"
    case .campsite: return "tent.fill"
    case .lodging: return "bed.double.fill"
    default: return "drop.fill"
    }
  }

  /// The disc's colour of `kind`.
  static func fill(_ kind: PlaceKind) -> UIColor {
    let colour = UInt32(truncatingIfNeeded: kind.colour)
    return UIColor(
      red: CGFloat((colour >> 16) & 0xFF) / 255, green: CGFloat((colour >> 8) & 0xFF) / 255,
      blue: CGFloat(colour & 0xFF) / 255, alpha: 1)
  }

  /// The name of a kind of place in the app's language, for a place without a name of its own.
  static func kindName(_ kindKey: String) -> String {
    switch kindKey {
    case "food": String(localized: "Food and drink", bundle: AppLanguage.bundle)
    case "supermarket": String(localized: "Supermarket", bundle: AppLanguage.bundle)
    case "bicycle": String(localized: "Bicycle shop", bundle: AppLanguage.bundle)
    case "railway": String(localized: "Railway station", bundle: AppLanguage.bundle)
    case "toilets": String(localized: "Toilets", bundle: AppLanguage.bundle)
    case "campsite": String(localized: "Campsite", bundle: AppLanguage.bundle)
    case "lodging": String(localized: "Hotel or guest house", bundle: AppLanguage.bundle)
    default: String(localized: "Drinking water", bundle: AppLanguage.bundle)
    }
  }

  /// A colour given as ARGB.
  private static func colour(_ argb: Int64) -> UIColor {
    let colour = UInt32(truncatingIfNeeded: argb)
    return UIColor(
      red: CGFloat((colour >> 16) & 0xFF) / 255, green: CGFloat((colour >> 8) & 0xFF) / 255,
      blue: CGFloat(colour & 0xFF) / 255, alpha: 1)
  }

  /// The greys of the knots off the route, see `map-planning` "Route knots stand out".
  private static let greyRing = colour(0xFF9A_A19C)
  private static let greyGlyph = colour(0xFF6B_736D)
  private static let darkDisc = colour(0xFF2A_2C2A)
  private static let darkRing = colour(0xFF8A_928C)
  private static let darkGlyph = colour(0xFFC9_CEC9)
  private static let darkGround = colour(0xFF1E_2320)

  /// The outlined disc's diameter, 0.8 of a knot badge's plate (22), and the dot's at zoom 14.
  private static let outline: CGFloat = 18
  private static let dot: CGFloat = 8

  /// The looks a place is drawn in on the map, see `PlaceLook`.
  static let looks: [PlaceLook] = [.greyDot, .dot, .grey, .close, .chosen]

  /// All kinds of places.
  static let kinds: [PlaceKind] = [.food, .supermarket, .bicycle, .railway, .water, .campsite, .lodging]

  /// The image of `kind` in `look` on the light or `dark` map, see `map-planning` "Places useful on
  /// a ride": a dot at zoom 14, an outlined disc from zoom 15, grey away from the route and in the
  /// kind's colour (a lighter tint on the dark map) close to it, and filled while its card shows.
  static func image(_ kind: PlaceKind, look: PlaceLook, dark: Bool) -> UIImage {
    let tint = colour(dark ? kind.darkColour : kind.colour)
    switch look {
    case .greyDot, .dot:
      return UIGraphicsImageRenderer(size: CGSize(width: dot, height: dot)).image { context in
        (dark ? darkGround : .white).setFill()
        context.cgContext.fillEllipse(in: CGRect(x: 0, y: 0, width: dot, height: dot))
        (look == .dot ? tint : (dark ? darkRing : greyRing)).setFill()
        context.cgContext.fillEllipse(in: CGRect(x: 1, y: 1, width: dot - 2, height: dot - 2))
      }
    case .grey, .close:
      let close = look == .close
      let ring = close ? tint : (dark ? darkRing : greyRing)
      let glyphColour = close ? tint : (dark ? darkGlyph : greyGlyph)
      let width: CGFloat = close ? 2 : 1.5
      return UIGraphicsImageRenderer(size: CGSize(width: outline, height: outline)).image { context in
        (dark ? darkDisc : .white).setFill()
        context.cgContext.fillEllipse(in: CGRect(x: 0, y: 0, width: outline, height: outline))
        ring.setStroke()
        context.cgContext.setLineWidth(width)
        context.cgContext.strokeEllipse(
          in: CGRect(x: 0, y: 0, width: outline, height: outline).insetBy(dx: width / 2, dy: width / 2))
        let side = outline * 0.56
        let configuration = UIImage.SymbolConfiguration(pointSize: side, weight: .semibold)
        if let symbol = UIImage(systemName: symbol(kind), withConfiguration: configuration)?
          .withTintColor(glyphColour, renderingMode: .alwaysOriginal)
        {
          let scale = min(side / symbol.size.width, side / symbol.size.height, 1)
          let width = symbol.size.width * scale
          let height = symbol.size.height * scale
          symbol.draw(in: CGRect(x: (outline - width) / 2, y: (outline - height) / 2, width: width, height: height))
        }
      }
    default:
      return image(kind)
    }
  }

  static func image(_ kind: PlaceKind) -> UIImage {
    let size = disc + 2 * edge
    let fill = fill(kind)
    return UIGraphicsImageRenderer(size: CGSize(width: size, height: size)).image { context in
      UIColor.white.setFill()
      context.cgContext.fillEllipse(in: CGRect(x: 0, y: 0, width: size, height: size))
      fill.setFill()
      context.cgContext.fillEllipse(in: CGRect(x: edge, y: edge, width: disc, height: disc))
      let configuration = UIImage.SymbolConfiguration(pointSize: glyph, weight: .semibold)
      if let symbol = UIImage(systemName: symbol(kind), withConfiguration: configuration)?
        .withTintColor(.white, renderingMode: .alwaysOriginal)
      {
        let scale = min(glyph / symbol.size.width, glyph / symbol.size.height, 1)
        let width = symbol.size.width * scale
        let height = symbol.size.height * scale
        symbol.draw(in: CGRect(x: (size - width) / 2, y: (size - height) / 2, width: width, height: height))
      }
    }
  }
}
