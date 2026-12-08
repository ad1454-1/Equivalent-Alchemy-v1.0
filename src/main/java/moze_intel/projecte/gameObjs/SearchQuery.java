package moze_intel.projecte.gameObjs;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * Search query for the transmutation menu, matching the original {@code SearchQueryParser}: implicit AND by whitespace,
 * {@code |} for OR, {@code (...)} for grouping, {@code @mod} namespace, {@code $min-max} EMC range, {@code #tag} item tag
 * and {@code "exact"} exact match. Bare words match the id, translation key or localized name.
 */
final class SearchQuery {

	private final Node root;

	private SearchQuery(Node root) {
		this.root = root;
	}

	static SearchQuery parse(String raw) {
		return new SearchQuery(new Parser(raw == null ? "" : raw.toLowerCase(java.util.Locale.ROOT)).parseOr());
	}

	boolean matches(String id, String name, String localized, Item item, long emc) {
		return root.test(id, name, localized, item, emc);
	}

	private interface Node {
		boolean test(String id, String name, String localized, Item item, long emc);
	}

	private static final class And implements Node {
		final List<Node> children = new ArrayList<>();

		@Override
		public boolean test(String id, String name, String localized, Item item, long emc) {
			for (Node c : children) {
				if (!c.test(id, name, localized, item, emc)) {
					return false;
				}
			}
			return true;
		}
	}

	private static final class Or implements Node {
		final List<Node> children = new ArrayList<>();

		@Override
		public boolean test(String id, String name, String localized, Item item, long emc) {
			for (Node c : children) {
				if (c.test(id, name, localized, item, emc)) {
					return true;
				}
			}
			return false;
		}
	}

	private static final class Leaf implements Node {
		final String kind;
		final String value;
		final long min;
		final long max;
		final TagKey<Item> tag;

		Leaf(String kind, String value, long min, long max, TagKey<Item> tag) {
			this.kind = kind;
			this.value = value;
			this.min = min;
			this.max = max;
			this.tag = tag;
		}

		@Override
		public boolean test(String id, String name, String localized, Item item, long emc) {
			return switch (kind) {
				case "word" -> id.contains(value) || name.contains(value) || localized.contains(value);
				case "exact" -> id.equals(value) || name.equals(value) || localized.equals(value);
				case "mod" -> id.startsWith(value + ":");
				case "range" -> emc >= min && emc <= max;
				case "tag" -> item.builtInRegistryHolder().is(tag);
				default -> true;
			};
		}
	}

	private static final class Parser {
		final List<String> tokens = new ArrayList<>();
		int pos;

		Parser(String s) {
			int i = 0;
			while (i < s.length()) {
				char c = s.charAt(i);
				if (c == '(' || c == ')' || c == '|') {
					tokens.add(String.valueOf(c));
					i++;
				} else if (Character.isWhitespace(c)) {
					i++;
				} else {
					int start = i;
					while (i < s.length()) {
						char d = s.charAt(i);
						if (Character.isWhitespace(d) || d == '(' || d == ')' || d == '|') {
							break;
						}
						i++;
					}
					tokens.add(s.substring(start, i));
				}
			}
		}

		Node parseOr() {
			Node first = parseAnd();
			if (first == null) {
				return new And();
			}
			Or or = null;
			while (peek("|")) {
				pos++;
				Node next = parseAnd();
				if (next == null) {
					break;
				}
				if (or == null) {
					or = new Or();
					or.children.add(first);
				}
				or.children.add(next);
			}
			return or == null ? first : or;
		}

		Node parseAnd() {
			And and = null;
			while (pos < tokens.size() && !peek(")") && !peek("|")) {
				Node atom = parseAtom();
				if (atom == null) {
					break;
				}
				if (and == null) {
					and = new And();
				}
				and.children.add(atom);
			}
			return and;
		}

		Node parseAtom() {
			if (peek("(")) {
				pos++;
				Node group = parseOr();
				if (peek(")")) {
					pos++;
				}
				return group;
			}
			if (pos >= tokens.size() || peek(")") || peek("|")) {
				return null;
			}
			String token = tokens.get(pos++);
			return leaf(token);
		}

		boolean peek(String t) {
			return pos < tokens.size() && tokens.get(pos).equals(t);
		}

		static Leaf leaf(String token) {
			if (token.startsWith("\"") && token.endsWith("\"") && token.length() > 2) {
				return new Leaf("exact", token.substring(1, token.length() - 1), 0, Long.MAX_VALUE, null);
			}
			if (token.startsWith("@") && token.length() > 1) {
				return new Leaf("mod", token.substring(1), 0, Long.MAX_VALUE, null);
			}
			if (token.startsWith("$") && token.length() > 1) {
				String range = token.substring(1);
				int dash = range.indexOf('-');
				try {
					if (dash < 0) {
						long v = Long.parseLong(range);
						return new Leaf("range", "", v, v, null);
					}
					long min = Long.parseLong(range.substring(0, dash));
					long max = Long.parseLong(range.substring(dash + 1));
					return new Leaf("range", "", min, max, null);
				} catch (NumberFormatException ignored) {
					return new Leaf("word", token, 0, Long.MAX_VALUE, null);
				}
			}
			if (token.startsWith("#") && token.length() > 1) {
				Identifier tagId = Identifier.tryParse(token.substring(1));
				if (tagId != null) {
					return new Leaf("tag", "", 0, Long.MAX_VALUE, TagKey.create(Registries.ITEM, tagId));
				}
			}
			return new Leaf("word", token, 0, Long.MAX_VALUE, null);
		}
	}
}
