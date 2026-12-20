// Build separately for Windows (-H windowsgui) or macOS. No shell or PATH lookup.
package main

import (
	"fmt"
	"os"
	"os/exec"
	"path/filepath"
	"runtime"
	"syscall"
)

func launch() error {
	exe, err := os.Executable()
	if err != nil {
		return err
	}
	exe, err = filepath.EvalSymlinks(exe)
	if err != nil {
		return err
	}
	dir := filepath.Dir(exe)
	if err := os.Chdir(dir); err != nil {
		return err
	}
	jar := filepath.Join(dir, "RawPick.jar")
	switch runtime.GOOS {
	case "windows":
		java := filepath.Join(dir, "runtime", "bin", "javaw.exe")
		return exec.Command(java, "-jar", jar).Start()
	case "darwin":
		java := filepath.Join(dir, "runtime", "Contents", "Home", "bin", "java")
		return syscall.Exec(java, []string{java, "-Xdock:name=RawPick", "-jar", jar}, os.Environ())
	default:
		return fmt.Errorf("unsupported platform: %s", runtime.GOOS)
	}
}

func main() {
	if err := launch(); err != nil {
		fmt.Fprintln(os.Stderr, "Cannot start RawPick:", err)
		os.Exit(1)
	}
}
