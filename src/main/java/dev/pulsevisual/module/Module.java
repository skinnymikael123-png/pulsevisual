package dev.pulsevisual.module;

public class Module {
	public final String name;
	public final String category;
	private boolean enabled;

	public Module(String name, String category, boolean enabled) {
		this.name = name;
		this.category = category;
		this.enabled = enabled;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
		Config.save();
	}

	public void toggle() {
		setEnabled(!enabled);
	}

	/** Used by Config on load so we don't write the file for every module. */
	void setSilently(boolean enabled) {
		this.enabled = enabled;
	}
}
