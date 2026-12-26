package cpw.mods.jarhandling;

/** Only the name: Forge's interfaces mention it, nothing in the browser has one. */
public interface SecureJar {
	enum Status {
		NONE, INVALID, UNVERIFIED, VERIFIED
	}
}
