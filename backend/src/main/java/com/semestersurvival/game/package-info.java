/**
 * The Semester Survival game engine.
 *
 * <p>Rule for this package and everything under it: plain Java only.
 * No Spring annotations, no JPA annotations, no Lombok. This is where the
 * OOP design lives (Student, Activity, WeekSimulator, events, exams), and it
 * must be testable with plain JUnit without starting Spring.
 *
 * <ul>
 *   <li>{@code student} - Student, StudentBuilder, StatType, traits, living situations</li>
 *   <li>{@code activity} - Activity and its subclasses, ActivityFactory</li>
 *   <li>{@code course} - Course, CourseProgress, ClassRoutine</li>
 *   <li>{@code assessment} - Assessment, ExamAssessment, GradingPolicy</li>
 *   <li>{@code event} - RandomEvent, Effect, EventChoice, EventEngine</li>
 *   <li>{@code sim} - WeekPlan, SimContext, WeekSimulator, SemesterPhase</li>
 *   <li>{@code multiplayer} - Room, Interaction, TurnBarrier (week 7)</li>
 * </ul>
 */
package com.semestersurvival.game;
