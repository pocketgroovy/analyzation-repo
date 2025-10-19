(function () {
  'use strict';

  var app = angular.module('BijinApp');
  app.controller('WorkingTimeDetailController',
    ['$modalInstance', 'errorHandler', 'subscriber', 'job', 'jobWorkingTimeResource', '$modal', 'settlement', 'modalName',
      function ($modalInstance, errorHandler, subscriber, job, jobWorkingTimeResource, $modal, settlement, modalName) {
        var ctrl = this;
        ctrl.settlement = settlement;
        ctrl.modalName = modalName;
        ctrl.subscriber = subscriber;
        ctrl.job = job;
        ctrl.jobId = job.id;
        ctrl.modelId = subscriber.modelId;
        ctrl.operationStartDatetime = 0;
        ctrl.operationEndDatetime = 0;
        ctrl.meetingDatetime = 0;

        jobWorkingTimeResource.getDetail({
          jobId: ctrl.jobId,
          modelId: ctrl.modelId
        },
          function (data) {
            ctrl.workStartDatetime = data.workStartDatetime;
            ctrl.workEndDatetime = data.workEndDatetime;
            ctrl.workMeetingDatetime = data.workMeetingDatetime;
            ctrl.operationStartDatetime = data.operationStartDatetime;
            ctrl.operationEndDatetime = data.operationEndDatetime;
            ctrl.meetingDatetime = data.meetingDatetime;
          }, function (err) {
            errorHandler.handle(err);
          }
        );

        ctrl.openWorkingTimeEditModal = function () {
          $modalInstance.dismiss();
          $modal.open({
            templateUrl: 'working_time_edit_modal',
            controller: 'WorkingTimeEditController as ctrl',
            size: 'lg',
            resolve: {
              subscriber: function () {
                return angular.copy(ctrl.subscriber);
              },
              job: function () {
                return angular.copy(ctrl.job);
              },
              workStartDatetime: function () {
                return angular.copy(ctrl.workStartDatetime);
              },
              workEndDatetime: function () {
                return angular.copy(ctrl.workEndDatetime);
              },
              workMeetingDatetime: function () {
                return angular.copy(ctrl.workMeetingDatetime);
              },
              operationStartDatetime: function () {
                return angular.copy(ctrl.operationStartDatetime);
              },
              operationEndDatetime: function () {
                return angular.copy(ctrl.operationEndDatetime);
              },
              meetingDatetime: function () {
                return angular.copy(ctrl.meetingDatetime);
              },
              modalName: function () {
                return ctrl.modalName;
              },
              settlement: function () {
                return ctrl.settlement;
              }
            }
          });
        }

        ctrl.dismiss = function (job) {
          $modalInstance.dismiss();
          if (modalName == 'job_subscriber_modal') {
            $modal.open({
              templateUrl: 'job_subscriber_modal',
              controller: 'JobSubscriberController as ctrl',
              size: 'lg',
              resolve: {
                job: function () {
                  return angular.copy(job);
                }
              }
            });
          }
          else if (modalName == 'settlement_subscriber_modal') {
            $modal.open({
              templateUrl: 'settlement_subscriber_modal',
              controller: 'SettlementSubscriberController as ctrl',
              size: 'lg',
              resolve: {
                settlement: function () {
                  return angular.copy(ctrl.settlement);
                }
              }
            });
          }
        }
      }
    ]);
})();
