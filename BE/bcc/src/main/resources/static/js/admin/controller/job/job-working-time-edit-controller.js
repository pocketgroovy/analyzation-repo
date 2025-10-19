(function () {
  "use strict";

  var app = angular.module("BijinApp");
  app.controller("WorkingTimeEditController", [
    "$scope",
    "$modalInstance",
    "errorHandler",
    "subscriber",
    "job",
    "jobWorkingTimeResource",
    "$modal",
    "hourValue",
    "minValueShort",
    "$timeout",
    "bootstrapModal",
    "operationStartDatetime",
    "operationEndDatetime",
    "meetingDatetime",
    "workStartDatetime",
    "workEndDatetime",
    "workMeetingDatetime",
    "modalName",
    "settlement",

    function (
      $scope,
      $modalInstance,
      errorHandler,
      subscriber,
      job,
      jobWorkingTimeResource,
      $modal,
      hourValue,
      minValueShort,
      $timeout,
      bootstrapModal,
      operationStartDatetime,
      operationEndDatetime,
      meetingDatetime,
      workStartDatetime,
      workEndDatetime,
      workMeetingDatetime,
      modalName,
      settlement
    ) {
      var ctrl = this;
      ctrl.modalName = modalName;
      ctrl.settlement = settlement;
      ctrl.job = job;
      ctrl.subscriber = subscriber;
      ctrl.hour = hourValue;
      ctrl.min = minValueShort;
      ctrl.jobId = job.id;
      ctrl.modelId = subscriber.modelId;
      ctrl.operationStartDatetime = operationStartDatetime;
      ctrl.operationEndDatetime = operationEndDatetime;
      ctrl.meetingDatetime = meetingDatetime;
      ctrl.workStartDatetime = workStartDatetime;
      ctrl.workEndDatetime = workEndDatetime;
      ctrl.workMeetingDatetime = workMeetingDatetime;

      $scope.showSubmitButton = function () {
        var showStartTime = ctrl.workStartDate && ctrl.workStartHour && ctrl.workStartMin;
        var showEndTime = ctrl.workEndDate && ctrl.workEndHour && ctrl.workEndMin;
        var showWorkingTime = ctrl.workingDate && ctrl.workingHour && ctrl.workingMin;
        var notShowStartTime = !ctrl.workStartDate && !ctrl.workStartHour && !ctrl.workStartMin;
        var notShowEndTime = !ctrl.workEndDate && !ctrl.workEndHour && !ctrl.workEndMin;
        var notShowWorkingTime = !ctrl.workingDate && !ctrl.workingHour && !ctrl.workingMin;
        var condition1 = (showStartTime && showEndTime && showWorkingTime) || (showStartTime && showEndTime && notShowWorkingTime) || (showStartTime && notShowEndTime && showWorkingTime) || (showStartTime && notShowEndTime && notShowWorkingTime);
        var condition2 = (showEndTime && showWorkingTime && showStartTime) || (showEndTime && showWorkingTime && notShowStartTime) || (showEndTime && notShowWorkingTime && showStartTime) || (showEndTime && notShowWorkingTime && notShowStartTime);
        var condition3 = (showWorkingTime && showStartTime && showEndTime) || (showWorkingTime && showStartTime && notShowEndTime) || (showWorkingTime && notShowStartTime && showEndTime) || (showWorkingTime && notShowStartTime && notShowEndTime);
        return condition1 || condition2 || condition3;
      };

      ctrl.datePicker = function ($event, openFlag) {
        // カレンダーUIの設定
        $event.preventDefault();
        $event.stopPropagation();
        $timeout(function () {
          ctrl[openFlag] = !ctrl[openFlag];
        });
      };

      function dateGet(ori) {
        // Date型の値を日付・時・分に分解する
        if (ori) {
          var dateData = new Date(ori);
          return {
            date:
              dateData.getFullYear() +
              "/" +
              (dateData.getMonth() + 1) +
              "/" +
              dateData.getDate(),
            hour: dateData.getHours(),
            min: dateData.getMinutes(),
          };
        }
      }

      function dateSet(date, hour, min) {
        // 日付・時・分をひとつのDate型の値に纏める
        if (!date) return null;
        return moment(
          Date.parse(date) +
          parseInt(hour, 10) * 3600000 +
          parseInt(min, 10) * 60000
        )._d;
      }

      //operation 1
      if (ctrl.operationStartDatetime) {
        const operationStartTime = dateGet(ctrl.operationStartDatetime);
        ctrl.workStartDate = new Date(operationStartTime.date);
        ctrl.workStartHour = String(operationStartTime.hour);
        ctrl.workStartMin = String(operationStartTime.min / 5);
      }

      //operation 2
      if (ctrl.operationEndDatetime) {
        const operationEndTime = dateGet(ctrl.operationEndDatetime);
        ctrl.workEndDate = new Date(operationEndTime.date);
        ctrl.workEndHour = String(operationEndTime.hour);
        ctrl.workEndMin = String(operationEndTime.min / 5);
      }

      //operation 3
      if (ctrl.meetingDatetime) {
        const meetingDatetime = dateGet(ctrl.meetingDatetime);
        ctrl.workingDate = new Date(meetingDatetime.date);
        ctrl.workingHour = String(meetingDatetime.hour);
        ctrl.workingMin = String(meetingDatetime.min / 5);
      }

      ctrl.save = function () {
        const startDateInfo = dateSet(
          ctrl.workStartDate,
          ctrl.workStartHour,
          ctrl.min[ctrl.workStartMin]
        );
        const endDateInfo = dateSet(
          ctrl.workEndDate,
          ctrl.workEndHour,
          ctrl.min[ctrl.workEndMin]
        );
        const workingDateInfo = dateSet(
          ctrl.workingDate,
          ctrl.workingHour,
          ctrl.min[ctrl.workingMin]
        );

        const data = {
          operationStartDatetime: startDateInfo,
          operationEndDatetime: endDateInfo,
          meetingDatetime: workingDateInfo,
        };

        jobWorkingTimeResource.updateInformation(
          {
            jobId: ctrl.jobId,
            modelId: ctrl.modelId
          },
          data,
          function () {
            bootstrapModal
              .alert("稼働終了日時を登録しました")
              .result.then(function () {
                $modalInstance.dismiss();
                $modal.open({
                  templateUrl: "working_time_detail_modal",
                  controller: "WorkingTimeDetailController as ctrl",
                  size: "lg",
                  resolve: {
                    subscriber: function () {
                      return angular.copy(ctrl.subscriber);
                    },
                    job: function () {
                      return angular.copy(ctrl.job);
                    },
                    settlement: function () {
                      return angular.copy(ctrl.settlement);;
                    },
                    modalName: function () {
                      return ctrl.modalName;
                    }
                  },
                });
              });
          },
          function (err) {
            errorHandler.handle(err);
            console.log(err);
          }
        );
      };
      ctrl.dismiss = function (subscriber, job) {
        $modal.open({
          templateUrl: "working_time_detail_modal",
          controller: "WorkingTimeDetailController as ctrl",
          size: "lg",
          resolve: {
            subscriber: function () {
              return subscriber;
            },
            job: function () {
              return job;
            },
            settlement: function () {
              return angular.copy(ctrl.settlement);;
            },
            modalName: function () {
              return ctrl.modalName;
            }
          }
        });
        $modalInstance.dismiss();
      };
    }
  ]);
})();
