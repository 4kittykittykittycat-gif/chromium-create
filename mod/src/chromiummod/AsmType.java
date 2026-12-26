package chromiummod;

/** The few things Forge asks ASM's Type for. The build swaps it in. */
public final class AsmType {
	private final String name;

	private AsmType(String name) {
		this.name = name;
	}

	public static AsmType getType(Class<?> c) {
		return new AsmType(getInternalName(c));
	}

	public static String getInternalName(Class<?> c) {
		return c.getName().replace('.', '/');
	}

	public String getInternalName() {
		return this.name;
	}

	public String getClassName() {
		return this.name.replace('/', '.');
	}

	@Override
	public boolean equals(Object o) {
		return o instanceof AsmType t && t.name.equals(this.name);
	}

	@Override
	public int hashCode() {
		return this.name.hashCode();
	}

	@Override
	public String toString() {
		return "L" + this.name + ";";
	}
}
