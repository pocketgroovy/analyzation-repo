(function(){
  'use strict';

  var app = angular.module('BijinApp');
  app.config(function(blockUIConfig) {
        blockUIConfig.requestFilter = function(config) {
            // If the request starts with '/api/quote' ...
            if(config.url.match(/^\/cast\/api\/subscriber($|\/).*/)) {
                return false; // ... don't block it.
            }
        };
    })
  app.controller('JobFormController',["$scope", "$rootScope", "$routeParams", "$location", "prefectureValue", "ageValue", "subscriberCheckResource", "subscriberResource", "blockUI", "errorHandler", "$modal", "$window", "castOfferTypeValueResource", "bootstrapModal",
    function($scope, $rootScope, $routeParams, $location, prefectureValue, ageValue, subscriberCheckResource, subscriberResource, blockUI, errorHandler, $modal, $window, castOfferTypeValueResource, bootstrapModal){
    var ctrl = this;
    var currentJobId = $routeParams.id;

        // hblab add 01/04/2021
        var offerTypeValue = {};
        castOfferTypeValueResource.query({}, function (response) {
            for(var i = 0 ; i < response.length ; i++){
                offerTypeValue[response[i].value] = response[i].tagName;
            }
        });
        // end hblab add 01/04/2021

    ctrl.offerTypeValues = offerTypeValue;
    ctrl.ageColumns = ageValue;
    ctrl.confirmFlg = false;
    //HBLAB 20210209  add default movie
    ctrl.movie = {name : null};

    if(!$rootScope.job){
        $rootScope.job = ctrl.job;
    }
    if(!$rootScope.auth && ctrl.auth){
        $rootScope.auth = ctrl.auth;
    }

    // モーダル
    ctrl.errorModal = function (message) {
        $modal.open({
            templateUrl: 'cast_modal',
            controller: 'CastModalController as ctrl',
            size: 'lg',
            resolve: {
                title: function() {
                    return angular.copy(null);
                },
                text : function() {
                    return angular.copy(message);
                },
                button : function() {
                    return angular.copy('閉じる');
                },
                isLogin : function() {
                    return angular.copy(false);
                },
                isReload : function() {
                    return angular.copy(false);
                },
                sysId : null
            }
        });
    };


    ctrl.jobFormModalToggle = function (error1, error2, error3, invalid, subscriber) {
        //Hblab 20210225 check type video
        var movieNames = (ctrl.movie.name && ctrl.movie.name != null) ? ctrl.movie.name.split('.') : null;
        var type = null;
        if (movieNames != null){
            type = (movieNames.length != 0) ? movieNames[movieNames.length - 1] : null;
        }

    	if (error1 || error2 ) {
    		bootstrapModal.castUiAlert('画像サイズが上限を超えています', null, '閉じる').result.then(function () {
			});
    	} else if (error3){
            bootstrapModal.castUiAlert('動画サイズが上限を超えています', null, '閉じる').result.then(function () {
            });
        } else if (type != null && type != 'mp4' && type !='mov' && type != 'MP4' && type !='MOV') {
            bootstrapModal.castUiAlert('動画の拡張子が指定のものではありません', null, '閉じる').result.then(function () {
            });
        } else if (invalid || (movieNames == null && (ctrl.job.movieCaption != null && ctrl.job.movieCaption != ""))) {
        	bootstrapModal.castUiAlert('エントリー必須項目が入力されていません', null, '閉じる').result.then(function () {
			});
        } else {
        	ctrl.subscriber.userId = ctrl.auth.userId;
        	ctrl.subscriber.preview1 = subscriber.case1img ? subscriber.case1img.preview : null;
        	ctrl.subscriber.preview2 = subscriber.case2img ? subscriber.case2img.preview : null;
        	ctrl.subscriber.previewImagePath = ctrl.auth.imagePath;

        	ctrl.subscriber.picture1 = subscriber.case1img ? subscriber.case1img : null;
        	ctrl.subscriber.picture2 = subscriber.case2img ? subscriber.case2img : null;

        	// HBLAB 20210121 fix bug uncheck require
        	ctrl.subscriber.check1 = ctrl.subscriber.check1 ? ctrl.subscriber.check1 : null;
            ctrl.subscriber.check2 = ctrl.subscriber.check2 ? ctrl.subscriber.check2 : null;
            ctrl.subscriber.check3 = ctrl.subscriber.check3 ? ctrl.subscriber.check3 : null;
            ctrl.subscriber.check4 = ctrl.subscriber.check4 ? ctrl.subscriber.check4 : null;
            ctrl.subscriber.check5 = ctrl.subscriber.check5 ? ctrl.subscriber.check5 : null;

            subscriberCheckResource.save(subscriber, function (data) {
        		$rootScope.subscriber = subscriber;
        		ctrl.confirmFlg = true;
        		document.documentElement.scrollTop = 0;
        	}, function (err) {
        		ctrl.confirmFlg = false;
        		var errMsg = ctrl.createErrorMessage(err);
        		ctrl.errorModal(errMsg);
        	});
        }
    };

    // エラーメッセージをセット
    ctrl.createErrorMessage = function (err) {

        var message = err.data.text + '<br /><br />';
        var errorMessage = "";
        for (var i=0 ;i<err.data.errors.length;i++){
            errorMessage = errorMessage + err.data.errors[i].message + '<br />';
        }
        return errorMessage;
    }

    $scope.$watch("ctrl.job", function(){
          //都道府県IDを分割
          if(ctrl.job.workPrefectureId){
              ctrl.job.workPrefectureIdArr = ctrl.job.workPrefectureId.split(",");
              ctrl.job.workPrefectureCount = 0
              ctrl.job.workPrefectureIdList = "";

              for(var j = 1;j <= 47;j++){
                  if(j != 1) ctrl.job.workPrefectureIdList += " ";
                  ctrl.job["workPrefectureId" + j] = ctrl.job.workPrefectureIdArr[j - 1] > 0 ? true : false;
                  ctrl.job.workPrefectureIdArr[j - 1] == 1 ? ctrl.job.workPrefectureCount += 1 : false ;
                  ctrl.job.workPrefectureIdList += ctrl.job["workPrefectureId" + j] ? prefectureValue[j] + " " : "";
              }

              if (ctrl.job.workPrefectureCount == 47) {
                  ctrl.job.workPrefectureIdList = "全国";
              }
          }
    });

    //各画面への遷移
    ctrl.changePage = function (path) {
        $window.location.pathname = path;
    };

    // 案件詳細へ遷移
    ctrl.changeJobDetail = function (job) {
        $window.location.pathname = '/cast/job/' + ctrl.job.jobToken;
    }

    // 修正する
    ctrl.return = function(){
        ctrl.confirmFlg = false;
    }

    // 応募する
    ctrl.save = function(subscriber){
        ctrl.subscriber.jobId = ctrl.job.jobId;

        if (ctrl.movie.name && ctrl.movie.name != null) {
            $.magnificPopup.open({
              items: {
                src: '#uploading-popup',
                type: 'inline',
              },
              modal: true
            });
        } else {
            blockUI.start()
        }
        subscriberResource.edit({subscriber:ctrl.subscriber, movie:ctrl.movie}, function (data) {
        if (ctrl.movie.name && ctrl.movie.name != null) {
               $window.location.pathname = '/cast/job-applying/';
            } else {
               $window.location.pathname = '/cast/job-finish/';
            }
        }, function (err) {
            if (ctrl.movie.name && ctrl.movie.name != null) {
                $.magnificPopup.close();
            } else {
                blockUI.start()
            }
            errorHandler.castUiHandle(err);
            console.log(err);
        });

    }

    //キャンセルポリシーモーダル
    ctrl.cancelPolicy = function () {

        if (localStorage.getItem("cast_cancel_policy") == "true") {
            ctrl.subscriber.check5 = !ctrl.subscriber.check5;
        } else {

          let modal = $modal.open({
              templateUrl: 'cancel_policy_modal',
              controller: 'CancelPolicyModalController as ctrl',
              size: 'lg',
              backdrop: 'static'
          });

          modal.result.then(function () {
              localStorage.setItem("cast_cancel_policy", true);
              ctrl.subscriber.check5 = true;
          }, function () {
          })
        }

    };


  }]);
})();
