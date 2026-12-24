import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { LoadState } from '../../components/load-state/load-state';
import { ProjectCard } from '../../components/project-card/project-card';
import { ProfileService } from '../../services/profile.service';
import { SkillService } from '../../services/skill.service';
import { ProjectService } from '../../services/project.service';
import { ExperienceService } from '../../services/experience.service';
import { initials } from '../../utils/initials';

const MS_PER_YEAR = 365.25 * 24 * 60 * 60 * 1000;

@Component({
  selector: 'app-home',
  imports: [RouterLink, MatButton, MatIcon, LoadState, ProjectCard],
  templateUrl: './home.html',
  styleUrl: './home.scss',
})
export class Home {
  // All shared, cached resources: no extra requests if other pages already loaded them
  protected readonly profile = inject(ProfileService).profile;
  private readonly skills = inject(SkillService).skills;
  private readonly projects = inject(ProjectService).projects;
  private readonly experiences = inject(ExperienceService).experiences;

  /** Set when the photo URL fails to load, so the page shows initials instead of a broken image. */
  protected readonly photoFailed = signal(false);

  protected readonly initials = computed(() => (this.profile.hasValue() ? initials(this.profile.value().fullName) : ''));

  /** Bio split into paragraphs: the first introduces you in the hero, the rest go in "About me". */
  protected readonly bioParagraphs = computed(() =>
    this.profile.hasValue()
      ? (this.profile.value().bio ?? '').split(/\n\s*\n/).map(p => p.trim()).filter(p => p.length > 0)
      : []
  );

  protected readonly currentJob = computed(() =>
    this.experiences.hasValue() ? this.experiences.value().content.find(job => job.currentlyWorking) ?? null : null
  );

  /** Top skills by proficiency (the API already returns them strongest first). */
  protected readonly topSkills = computed(() => (this.skills.hasValue() ? this.skills.value().content.slice(0, 10) : []));

  /** Newest three projects. */
  protected readonly featuredProjects = computed(() => (this.projects.hasValue() ? this.projects.value().content.slice(0, 3) : []));

  /**
   * Headline numbers. Years = the sum of each job's duration, so gaps between jobs don't count.
   * Each stat is only shown once its data has loaded and is non-zero.
   */
  protected readonly stats = computed(() => {
    const stats: { value: string; label: string }[] = [];
    if (this.experiences.hasValue()) {
      const jobs = this.experiences.value().content;
      const years = jobs.reduce((total, job) => {
        const end = job.currentlyWorking || !job.endDate ? Date.now() : Date.parse(job.endDate);
        return total + Math.max(0, end - Date.parse(job.startDate)) / MS_PER_YEAR;
      }, 0);
      if (years >= 1) {
        stats.push({ value: `${Math.floor(years)}+`, label: 'Years of experience' });
      }
      const companies = new Set(jobs.map(job => job.companyName)).size;
      if (companies > 0) {
        stats.push({ value: `${companies}`, label: companies === 1 ? 'Company' : 'Companies' });
      }
    }
    if (this.projects.hasValue() && this.projects.value().totalElements > 0) {
      stats.push({ value: `${this.projects.value().totalElements}`, label: 'Projects' });
    }
    if (this.skills.hasValue() && this.skills.value().totalElements > 0) {
      stats.push({ value: `${this.skills.value().totalElements}`, label: 'Technologies' });
    }
    return stats;
  });
}
