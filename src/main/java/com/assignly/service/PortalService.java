package com.assignly.service;

import com.assignly.model.PortalSnapshot;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;

public class PortalService {
    public static final String SIS_LOGIN_URL = "https://sis.cuiatd.edu.pk/login.aspx";
    private static final Gson GSON = new Gson();

    public void enableAutoLogin(WebEngine webEngine, String registrationNo, String password) {
        if (registrationNo == null || registrationNo.isBlank() || password == null || password.isBlank()) {
            return;
        }
        // Single-element array to allow mutation from within the lambda closure.
        // The script fires at most once per WebEngine session — if the user needs to
        // re-attempt (e.g., wrong credentials), showCaptchaDialog() creates a new
        // WebEngine which gets a fresh enableAutoLogin() call with a fresh guard.
        final boolean[] injected = {false};
        webEngine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (!injected[0] && newState == Worker.State.SUCCEEDED) {
                String loc = webEngine.getLocation() != null ? webEngine.getLocation().toLowerCase() : "";
                String title = webEngine.getTitle() != null ? webEngine.getTitle().toLowerCase() : "";
                
                if (!loc.contains("cdn-cgi") && !title.contains("just a moment") && loc.contains("login.aspx")) {
                    injected[0] = true;
                    String script = buildAutoLoginScript(registrationNo, password);
                    webEngine.executeScript(script);
                }
            }
        });
    }

    public PortalSnapshot captureSnapshot(WebEngine webEngine) {
        Object raw = webEngine.executeScript(buildSnapshotScript());
        if (raw == null) {
            throw new IllegalStateException("Portal snapshot script returned no data.");
        }
        String json = String.valueOf(raw);
        if (json.isBlank() || "null".equalsIgnoreCase(json)) {
            throw new IllegalStateException("Portal snapshot contains no serializable data.");
        }
        try {
            PortalSnapshot snapshot = GSON.fromJson(json, PortalSnapshot.class);
            return snapshot == null ? new PortalSnapshot() : snapshot;
        } catch (JsonSyntaxException ex) {
            throw new IllegalStateException("Portal snapshot format was invalid.", ex);
        }
    }

    public void applyDarkOverlay(WebEngine webEngine, boolean enabled) {
        // Fast-path URL check in Java before even evaluating JavaScript
        String loc = webEngine.getLocation();
        if (loc != null && (loc.contains("/cdn-cgi/") || loc.contains("challenge-platform"))) {
            return;
        }

        String script = """
            (function() {
              // Strict safety guard to prevent style injection from polluting DOM during a challenge
              const isCaptchaActive = document.querySelector('[id*="cf-challenge"]') != null || 
                                      document.querySelector('.cf-turnstile') != null || 
                                      document.querySelector('iframe[src*="cloudflare"]') != null ||
                                      document.title.toLowerCase().includes('just a moment') ||
                                      (document.body && document.body.innerHTML.toLowerCase().includes('cloudflare'));
                                      
              if (isCaptchaActive || window.location.href.includes('cdn-cgi')) {
                  return; // Abort injection
              }

              const styleId = 'assignly-dark-overlay';
              let style = document.getElementById(styleId);
              if (%s) {
                if (!style) {
                  style = document.createElement('style');
                  style.id = styleId;
                  style.textContent = 'html { filter: invert(0.92) hue-rotate(180deg) contrast(0.95); } img, video, iframe { filter: invert(1) hue-rotate(180deg); }';
                  document.head.appendChild(style);
                }
              } else if (style) {
                style.remove();
              }
            })();
            """.formatted(enabled ? "true" : "false");
        webEngine.executeScript(script);
    }

    public String buildAutoLoginScript(String registrationNo, String password) {
        String escapedRegistration = escapeForJs(registrationNo);
        String escapedPassword = escapeForJs(password);
        return """
            (function() {
              if (window.__assignly_autologin_interval) {
                  clearInterval(window.__assignly_autologin_interval);
              }
              window.__assignly_autologin_interval = setInterval(function() {
                  try {
                      var isCaptcha = document.querySelector('[id*="cf-challenge"]') != null || 
                                      document.title.toLowerCase().indexOf('just a moment') !== -1;
                      if (isCaptcha) return;

                      // Nuke modals
                      var modals = document.querySelectorAll('.modal, [id*=modal], [id*=Modal], .overlay, [id*=Announcement], .modal-backdrop, .fade.show');
                      for (var i = 0; i < modals.length; i++) {
                          if (modals[i] && modals[i].parentNode) {
                              modals[i].parentNode.removeChild(modals[i]);
                          }
                      }

                      var reg = '%s';
                      var pass = '%s';
                      var parts = reg.split('-');

                      var sessSel = document.querySelector('select[name*=session], select[name*=Session], select[id*=session], select[id*=Session]');
                      var progSel = document.querySelector('select[name*=program], select[name*=Program], select[id*=program], select[id*=Program]');
                      var rollInp = document.querySelector('input[name*=rollno], input[name*=RollNo], input[name*=roll], input[id*=rollno], input[id*=RollNo], input[placeholder*="Roll"], input[id*="txtRegNo"], input[name*="Reg"], input[id*="Reg"], input[type="text"]:not([readonly])');

                      if (parts.length === 3 && sessSel && progSel && rollInp) {
                          var season = parts[0].toUpperCase().indexOf('SP') !== -1 ? 'spring' : 'fall';
                          var year = parts[0].replace(/[^0-9]/g, '');
                          for (var j = 0; j < sessSel.options.length; j++) {
                              var st = sessSel.options[j].text.toLowerCase();
                              if ((st.indexOf(season) !== -1 && st.indexOf(year) !== -1) || sessSel.options[j].value.toLowerCase().indexOf(parts[0].toLowerCase()) !== -1) {
                                  sessSel.selectedIndex = j;
                                  sessSel.dispatchEvent(new Event('change', { bubbles: true }));
                                  break;
                              }
                          }
                          for (var k = 0; k < progSel.options.length; k++) {
                              var pt = progSel.options[k].text.toLowerCase();
                              var pv = progSel.options[k].value.toLowerCase();
                              var p = parts[1].toLowerCase();
                              if (pt === p || pv === p || pt.indexOf(p) !== -1) {
                                  progSel.selectedIndex = k;
                                  progSel.dispatchEvent(new Event('change', { bubbles: true }));
                                  break;
                              }
                          }
                          if (rollInp.value === '') {
                              rollInp.value = parts[2];
                              rollInp.dispatchEvent(new Event('change', { bubbles: true }));
                          }
                      } else {
                          var regInp = document.querySelector('#txtusername, #txtregNo, #txtLoginID, input[name*=reg], input[name*=login], input[type=text]');
                          if (regInp && regInp.value === '') {
                              regInp.value = reg;
                              regInp.dispatchEvent(new Event('change', { bubbles: true }));
                          }
                      }

                      var isDashboard = false;
                      if (document.body) {
                          var html = document.body.innerHTML.toLowerCase();
                          isDashboard = html.indexOf('sign out') !== -1 || 
                                        html.indexOf('total registered courses') !== -1 ||
                                        html.indexOf('missing documents') !== -1 ||
                                        html.indexOf('date sheet') !== -1 ||
                                        html.indexOf('student profile') !== -1 ||
                                        (document.querySelector('input[type=password]') == null && html.length > 5000);
                      }
                      if (isDashboard) {
                          document.body.style.display = 'none';
                          if (document.title.indexOf('ASSIGNLY_READY') === -1) {
                              document.title = 'ASSIGNLY_READY';
                          }
                          return;
                      }

                      var passInp = document.querySelector('#txtpassword, #txtPassword, input[name*=password], input[type=password]');
                      if (passInp && passInp.value === '') {
                          passInp.value = pass;
                          passInp.dispatchEvent(new Event('change', { bubbles: true }));
                      }

                      var btn = document.querySelector('button[type=submit], input[type=submit], button[id*=login], button[id*=Login], button[name*=login], input[id*=login], button.btn-primary');
                      if (btn && !btn.disabled) {
                          clearInterval(window.__assignly_autologin_interval);
                          btn.click();
                      }
                  } catch (e) {
                      console.error("AutoLogin Error: " + e);
                  }
              }, 500);
            })();
            """.formatted(escapedRegistration, escapedPassword);
    }

    private String buildSnapshotScript() {
        return """
            (function() {
              function text(node) {
                return (node && node.innerText ? node.innerText : '').replace(/\\s+/g, ' ').trim();
              }

              const rows = Array.from(document.querySelectorAll('table tr'));
              const assignments = rows
                .map(row => Array.from(row.querySelectorAll('th, td')).map(cell => text(cell)))
                .filter(cells => cells.length >= 2)
                .filter(cells => /assign|quiz|lab|project|task|homework/i.test(cells.join(' ')))
                .slice(0, 20)
                .map(cells => ({
                  title: cells[0] || 'Assignment',
                  description: cells.slice(1, cells.length - 2).join(' | ') || '',
                  dueDate: cells[cells.length - 1] || '',
                  status: cells.length > 2 ? cells[cells.length - 2] : 'Pending'
                }));

              const announcementNodes = Array.from(document.querySelectorAll('h1,h2,h3,h4,p,span,li,a'));
              const announcementTexts = announcementNodes
                .map(node => text(node))
                .filter(line => /announcement|notice|important|circular/i.test(line))
                .slice(0, 20);
              const announcements = announcementTexts.map(line => ({
                title: line.length > 90 ? line.substring(0, 90) + '...' : line,
                content: line,
                publishDate: new Date().toISOString()
              }));

              const bodyText = text(document.body);
              const attendance = (bodyText.match(/attendance[^\\n\\r]{0,40}/i) || [''])[0];
              const results = (bodyText.match(/(cgpa|gpa|result)[^\\n\\r]{0,40}/i) || [''])[0];
              const timetable = (bodyText.match(/timetable[^\\n\\r]{0,60}/i) || [''])[0];
              const notifications = bodyText
                .split(/[\\.\\n]/)
                .map(x => x.trim())
                .filter(line => /deadline|due|submit|quiz|assignment|notice/i.test(line))
                .slice(0, 20);

              return JSON.stringify({
                assignments: assignments,
                announcements: announcements,
                notifications: notifications,
                attendanceSummary: attendance,
                resultSummary: results,
                timetableSummary: timetable
              });
            })();
            """;
    }

    private String escapeForJs(String value) {
        return value.replace("\\", "\\\\").replace("'", "\\'");
    }
}
